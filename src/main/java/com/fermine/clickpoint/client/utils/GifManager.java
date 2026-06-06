package com.fermine.clickpoint.client.utils;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class GifManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, GifContainer> CACHE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, CompletableFuture<GifContainer>> LOADING_TASKS = new ConcurrentHashMap<>();

    /**
     * Checks if a GIF is currently stored in VRAM.
     * Used by elements to detect if they need to re-request after a cache clear.
     */
    public static boolean isCached(ResourceLocation loc) {
        return CACHE.containsKey(loc);
    }

    public static GifContainer getOrLoadGif(ResourceLocation loc) {
        if (CACHE.containsKey(loc)) {
            return CACHE.get(loc);
        }

        if (!LOADING_TASKS.containsKey(loc)) {
            CompletableFuture<GifContainer> task = CompletableFuture.supplyAsync(() -> {
                try {
                    Minecraft mc = Minecraft.getInstance();
                    Optional<Resource> resourceOptional = mc.getResourceManager().getResource(loc);

                    if (resourceOptional.isEmpty()) {
                        throw new FileNotFoundException("Resource path not found: " + loc);
                    }

                    try (InputStream is = resourceOptional.get().open()) {
                        ImageInputStream iis = ImageIO.createImageInputStream(is);
                        ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
                        reader.setInput(iis);

                        int count = reader.getNumImages(true);
                        if (count <= 0) {
                            reader.dispose();
                            return null;
                        }

                        BufferedImage firstFrame = reader.read(0);
                        int width = firstFrame.getWidth();
                        int height = firstFrame.getHeight();

                        // Prevent memory-bombing by rejecting massive textures
                        if (width > 4096 || height > 4096) {
                            LOGGER.warn("[ClickPoint] GIF is too large to safely render ({}x{}): {}", width, height, loc);
                            reader.dispose();
                            return null;
                        }

                        // Canvas setup for disposal method handling
                        BufferedImage canvas = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
                        Graphics2D g2d = canvas.createGraphics();

                        List<NativeImage> nativeFrames = new ArrayList<>();

                        for (int i = 0; i < count; i++) {
                            BufferedImage frame = reader.read(i);

                            // 1. Draw frame over current canvas state
                            g2d.setComposite(AlphaComposite.SrcOver);
                            g2d.drawImage(frame, 0, 0, null);

                            // 2. Transfer to NativeImage
                            NativeImage ni = new NativeImage(width, height, true);
                            for (int y = 0; y < height; y++) {
                                for (int x = 0; x < width; x++) {
                                    int argb = canvas.getRGB(x, y);
                                    int a = (argb >> 24) & 0xFF;
                                    int r = (argb >> 16) & 0xFF;
                                    int g = (argb >> 8) & 0xFF;
                                    int b = argb & 0xFF;

                                    // ABGR re-ordering for Minecraft
                                    int abgr = (a << 24) | (b << 16) | (g << 8) | r;
                                    ni.setPixelRGBA(x, y, abgr);
                                }
                            }
                            nativeFrames.add(ni);

                            // 3. Metadata/Disposal Logic
                            String disposal = "none";
                            try {
                                javax.imageio.metadata.IIOMetadata metadata = reader.getImageMetadata(i);
                                org.w3c.dom.Node root = metadata.getAsTree("javax_imageio_gif_image_1.0");
                                for (int j = 0; j < root.getChildNodes().getLength(); j++) {
                                    org.w3c.dom.Node node = root.getChildNodes().item(j);
                                    if (node.getNodeName().equalsIgnoreCase("GraphicControlExtension")) {
                                        disposal = ((org.w3c.dom.Element) node).getAttribute("disposalMethod");
                                        break;
                                    }
                                }
                            } catch (Exception ignored) {}

                            // 4. Clean canvas if required for next frame
                            if (disposal.equals("restoreToBackgroundColor") || disposal.equals("restoreToPrevious")) {
                                g2d.setComposite(AlphaComposite.Clear);
                                g2d.fillRect(0, 0, width, height);
                            }
                        }

                        g2d.dispose();
                        reader.dispose();

                        return mc.submit(() -> {
                            List<ResourceLocation> frameLocs = new ArrayList<>();
                            for (int i = 0; i < nativeFrames.size(); i++) {
                                NativeImage ni = nativeFrames.get(i);
                                String framePath = "dynamic_gif/" + loc.getNamespace() + "/" + loc.getPath().replace(".gif", "") + "_f" + i;
                                ResourceLocation frameLoc = ResourceLocation.fromNamespaceAndPath(loc.getNamespace(), framePath.toLowerCase());

                                mc.getTextureManager().register(frameLoc, new DynamicTexture(ni));
                                frameLocs.add(frameLoc);
                            }

                            GifContainer container = new GifContainer(frameLocs, count);
                            CACHE.put(loc, container);
                            return container;
                        }).get();
                    }
                } catch (Exception e) {
                    LOGGER.error("[ClickPoint] Failed to decode GIF: {}", loc, e);
                    return null;
                }
            }, Util.backgroundExecutor());

            LOADING_TASKS.put(loc, task);
        }

        CompletableFuture<GifContainer> ongoingTask = LOADING_TASKS.get(loc);
        if (ongoingTask != null && ongoingTask.isDone()) {
            try {
                GifContainer container = ongoingTask.get();
                LOADING_TASKS.remove(loc);
                return container;
            } catch (Exception e) {
                LOADING_TASKS.remove(loc);
            }
        }
        return null;
    }

    public static void clearCache() {
        Minecraft mc = Minecraft.getInstance();
        CACHE.forEach((loc, container) -> {
            for (ResourceLocation frameLoc : container.frames()) {
                mc.getTextureManager().release(frameLoc);
            }
        });
        CACHE.clear();
        LOADING_TASKS.forEach((loc, future) -> future.cancel(true));
        LOADING_TASKS.clear();
        LOGGER.info("[ClickPoint] VRAM Flush: Dynamic textures released.");
    }

    private static int colorToABGR(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }

    public record GifContainer(List<ResourceLocation> frames, int frameCount) {}
}