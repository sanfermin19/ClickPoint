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

    /**
     * Obtains the polymorphic MapCodec registered for this specific element variety.
     */
    MapCodec<? extends IClickPointElement> getTypeCodec();

    /**
     * Identifies the uniquely assigned registry entry key identifier for logs/editor tracking.
     */
    ResourceLocation getType();

    // Position and Sizing Accessors
    int getX();
    int getY();
    void setPosition(int x, int y);

    int getWidth();
    int getHeight();

    /**
     * Executes the element-specific drawing instructions safely isolated to the Client side.
     */
    void render(GuiGraphics guiGraphics, int mouseX, int mouseY, DeltaTracker deltaTracker);

    /**
     * Creates a fully detached, isolated instance copy of this element to prevent global registry mutation.
     */
    IClickPointElement copy();

    // Default Interaction Handlers
    default boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= getX() && mouseX < getX() + getWidth() &&
                mouseY >= getY() && mouseY < getY() + getHeight();
    }

    default boolean mouseClicked(double mouseX, double mouseY, int button) {
        return isMouseOver(mouseX, mouseY);
    }
}