package com.fermine.clickpoint.client.layout;

import com.fermine.clickpoint.ClickPoint;
import com.fermine.clickpoint.client.elements.elements.SpriteElement;
import com.fermine.clickpoint.client.utils.GifToSpriteConverter;
import net.minecraft.resources.ResourceLocation;

public class ClientLayoutProcessor {
    public static void processSprites(UiLayout layout) {
        layout.elements().forEach((id, element) -> {
            if (element instanceof SpriteElement sprite) {
                ResourceLocation tex = sprite.getTexture();
                if (tex.getPath().endsWith(".gif")) {
                    ResourceLocation sheet = GifToSpriteConverter.registerGifAsSprite(tex);
                    if (sheet != null) {
                        sprite.setTexture(sheet);
                        ClickPoint.LOGGER.info("Baking GIF for modpack: {} -> {}", tex, sheet);
                    }
                }
            }
        });
    }
}