package com.fermine.clickpoint.client.utils;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.server.packs.resources.Resource;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;
import java.awt.AlphaComposite;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.FileNotFoundException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class GifToSpriteConverter {

    public record UnregisteredFrames(List<NativeImage> frames, int frameWidth, int frameHeight) {}

    /**
     * Extracts individual GIF frames as individual standalone NativeImages to prevent GPU texture dimension crashes.
     */
    public static UnregisteredFrames convertGifToNative(Resource resource, String debugPath) throws Exception {
        try (InputStream is = resource.open()) {
            ImageInputStream iis = ImageIO.createImageInputStream(is);
            ImageReader reader = ImageIO.getImageReadersByFormatName("gif").next();
            reader.setInput(iis);

            int count = reader.getNumImages(true);
            if (count <= 0) {
                reader.dispose();
                throw new FileNotFoundException("GIF contains no frames: " + debugPath);
            }

            int frameWidth = reader.read(0).getWidth();
            int frameHeight = reader.read(0).getHeight();

            List<NativeImage> extractedFrames = new ArrayList<>();
            BufferedImage canvas = new BufferedImage(frameWidth, frameHeight, BufferedImage.TYPE_INT_ARGB);
            Graphics2D canvasGraphics = canvas.createGraphics();

            for (int i = 0; i < count; i++) {
                BufferedImage frame = reader.read(i);
                canvasGraphics.setComposite(AlphaComposite.SrcOver);
                canvasGraphics.drawImage(frame, 0, 0, null);

                // Create a standalone image for this single frame
                NativeImage ni = new NativeImage(frameWidth, frameHeight, true);
                for (int y = 0; y < frameHeight; y++) {
                    for (int x = 0; x < frameWidth; x++) {
                        int argb = canvas.getRGB(x, y);
                        int a = (argb >> 24) & 0xFF;
                        int r = (argb >> 16) & 0xFF;
                        int g = (argb >> 8) & 0xFF;
                        int b = argb & 0xFF;
                        ni.setPixelRGBA(x, y, (a << 24) | (b << 16) | (g << 8) | r);
                    }
                }
                extractedFrames.add(ni);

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

                if (disposal.equals("restoreToBackgroundColor") || disposal.equals("restoreToPrevious")) {
                    canvasGraphics.setComposite(AlphaComposite.Clear);
                    canvasGraphics.fillRect(0, 0, frameWidth, frameHeight);
                }
            }

            canvasGraphics.dispose();
            reader.dispose();

            return new UnregisteredFrames(extractedFrames, frameWidth, frameHeight);
        }
    }
}