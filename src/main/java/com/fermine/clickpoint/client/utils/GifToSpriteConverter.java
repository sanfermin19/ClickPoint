package com.fermine.clickpoint.client.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import com.mojang.blaze3d.platform.NativeImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class GifToSpriteConverter {

    /**
     * Converts a GIF from your assets into a registered Minecraft Texture (Sprite Sheet).
     * @param originalGif The path to your gif (e.g., "textures/sprites/dead-demons.gif")
     * @return A ResourceLocation for the generated PNG strip.
     */
    public static ResourceLocation registerGifAsSprite(ResourceLocation originalGif) {
        try {
            // 1. Load the GIF from resources
            InputStream is = Minecraft.getInstance().getResourceManager().getResource(originalGif).get().open();
            ImageInputStream iis = ImageIO.createImageInputStream(is);
            ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
            reader.setInput(iis);

            int frameCount = reader.getNumImages(true);
            List<BufferedImage> frames = new ArrayList<>();
            int frameWidth = 0, frameHeight = 0;

            // 2. Extract frames and find dimensions
            for (int i = 0; i < frameCount; i++) {
                BufferedImage frame = reader.read(i);
                frames.add(frame);
                frameWidth = Math.max(frameWidth, frame.getWidth());
                frameHeight = Math.max(frameHeight, frame.getHeight());
            }

            // 3. Stitch frames into one long horizontal BufferedImage
            BufferedImage sheet = new BufferedImage(frameWidth * frameCount, frameHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = sheet.createGraphics();
            for (int i = 0; i < frameCount; i++) {
                g.drawImage(frames.get(i), i * frameWidth, 0, null);
            }
            g.dispose();

            // 4. Convert BufferedImage to Minecraft's NativeImage
            NativeImage nativeImage = new NativeImage(sheet.getWidth(), sheet.getHeight(), true);
            for (int y = 0; y < sheet.getHeight(); y++) {
                for (int x = 0; x < sheet.getWidth(); x++) {
                    // ARGB to ABGR (Minecraft uses ABGR)
                    int argb = sheet.getRGB(x, y);
                    nativeImage.setPixelRGBA(x, y, colorToABGR(argb));
                }
            }

            // 5. Register with Minecraft's TextureManager
            ResourceLocation spriteLoc = ResourceLocation.fromNamespaceAndPath(
                    originalGif.getNamespace(),
                    originalGif.getPath().replace(".gif", "_sheet")
            );

            Minecraft.getInstance().getTextureManager().register(spriteLoc, new DynamicTexture(nativeImage));

            return spriteLoc;

        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

    private static int colorToABGR(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r = (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return (a << 24) | (b << 16) | (g << 8) | r;
    }
}