package com.fermine.clickpoint.client.screens;

import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class PlayScreen extends ClickPointScreen {

    public PlayScreen(ResourceLocation layoutId, Map<ResourceLocation, IClickPointElement> elements) {
        super(layoutId, elements, Component.literal("ClickPoint - " + layoutId.toString()));
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        Minecraft mc = Minecraft.getInstance();
        for (IClickPointElement element : this.elements.values()) {
            element.render(guiGraphics, mouseX, mouseY, mc.getTimer());
        }
    }
}