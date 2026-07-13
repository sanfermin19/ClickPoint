package com.fermine.clickpoint.client.utils;

import com.mojang.logging.LogUtils;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;

import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

public class GifManager {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceLocation, FrameContainer> CACHE = new ConcurrentHashMap<>();
    private static final Map<ResourceLocation, Boolean> LOADING_MARKERS = new ConcurrentHashMap<>();

    @SuppressWarnings("unused")
    public static boolean isCached(ResourceLocation loc) {
        return CACHE.containsKey(loc);
    }

    public static FrameContainer getOrLoadGif(ResourceLocation loc) {
        if (CACHE.containsKey(loc)) {
            return CACHE.get(loc);
        }

        if (LOADING_MARKERS.putIfAbsent(loc, true) == null) {
            CompletableFuture.supplyAsync(() -> {
                try {
                    Minecraft mc = Minecraft.getInstance();
                    Optional<Resource> resourceOptional = mc.getResourceManager().getResource(loc);

                    if (resourceOptional.isEmpty()) {
                        throw new FileNotFoundException("Could not find GIF resource asset location: " + loc);
                    }

                    GifToSpriteConverter.UnregisteredFrames unread = GifToSpriteConverter.convertGifToNative(resourceOptional.get(), loc.toString());

                    mc.execute(() -> {
                        List<ResourceLocation> registeredFrameLocations = new ArrayList<>();
                        String basePath = loc.getPath().replace(".gif", "").toLowerCase();

                        for (int i = 0; i < unread.frames().size(); i++) {
                            ResourceLocation frameLoc = ResourceLocation.fromNamespaceAndPath(
                                    loc.getNamespace(),
                                    "textures/dynamic_gif/" + basePath + "_frame_" + i
                            );
                            mc.getTextureManager().register(frameLoc, new DynamicTexture(unread.frames().get(i)));
                            registeredFrameLocations.add(frameLoc);
                        }

                        CACHE.put(loc, new FrameContainer(registeredFrameLocations, unread.frameWidth(), unread.frameHeight()));
                        LOADING_MARKERS.remove(loc);
                        LOGGER.info("[ClickPoint] Async registered {} GIF frame textures for: {}", unread.frames().size(), loc);
                    });

                } catch (Exception e) {
                    LOGGER.error("[ClickPoint] Async GIF compilation failed for {}", loc, e);
                    LOADING_MARKERS.remove(loc);
                }
                return null;
            }, Util.backgroundExecutor());
        }

        return null;
    }

    public static void clearCache() {
        Minecraft mc = Minecraft.getInstance();
        CACHE.forEach((loc, container) -> {
            for (ResourceLocation frameLoc : container.frameLocations()) {
                mc.getTextureManager().release(frameLoc);
            }
        });
        CACHE.clear();
        LOADING_MARKERS.clear();
        LOGGER.info("[ClickPoint] Frame Texture Cache Flushed.");
    }

    public record FrameContainer(List<ResourceLocation> frameLocations, int frameWidth, int frameHeight) {
        public int frameCount() {
            return frameLocations.size();
        }
    }
}