package com.fermine.clickpoint.client.elements.utils;

import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.function.Function;

public interface IClickPointElement {

    static Codec<IClickPointElement> codec() {
        return ClickPointRegistries.REGISTRY.byNameCodec()
                .dispatch(
                        "type",
                        IClickPointElement::getTypeCodec,
                        Function.identity()
                );
    }

    MapCodec<? extends IClickPointElement> getTypeCodec();
    ResourceLocation getType();

    // Position and Sizing Accessors
    int getX();
    int getY();
    void setPosition(int x, int y);

    int getWidth();
    int getHeight();

    void render(GuiGraphics guiGraphics, int mouseX, int mouseY, DeltaTracker deltaTracker);
    IClickPointElement copy();

    default boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= getX() && mouseX < getX() + getWidth() &&
                mouseY >= getY() && mouseY < getY() + getHeight();
    }

    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        return isMouseOver(mouseX, mouseY);
    }
}