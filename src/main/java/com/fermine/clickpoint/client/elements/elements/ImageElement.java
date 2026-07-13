package com.fermine.clickpoint.client.elements.elements;

import com.fermine.clickpoint.client.animation.Keyframe;
import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class ImageElement extends BaseElement {

    public static final MapCodec<ImageElement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.INT.fieldOf("x").forGetter(BaseElement::getX),
            Codec.INT.fieldOf("y").forGetter(BaseElement::getY),
            Codec.INT.fieldOf("width").forGetter(BaseElement::getWidth),
            Codec.INT.fieldOf("height").forGetter(BaseElement::getHeight),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(BaseElement::getTexture),
            Keyframe.CODEC.listOf().optionalFieldOf("keyframes", List.of()).forGetter(BaseElement::getKeyframes),
            Codec.STRING.optionalFieldOf("command", "").forGetter(BaseElement::getCommand)
    ).apply(inst, ImageElement::new));

    public ImageElement(int x, int y, int width, int height, ResourceLocation texture, List<Keyframe> keyframes, String command) {
        super(x, y, width, height, texture);
        this.keyframes.addAll(keyframes);
        this.command = command;
    }

    protected ImageElement(ImageElement other) {
        super(other);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, DeltaTracker deltaTracker) {
        AnimationState state = getAnimationState(deltaTracker.getGameTimeDeltaTicks());

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(state.x(), state.y(), 0);

        float pivotX = this.width / 2f;
        float pivotY = this.height / 2f;
        guiGraphics.pose().translate(pivotX, pivotY, 0);

        if (state.rotation() != 0) {
            guiGraphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(state.rotation()));
        }

        if (state.scaleX() != 1.0f || state.scaleY() != 1.0f) {
            guiGraphics.pose().scale(state.scaleX(), state.scaleY(), 1.0f);
        }

        guiGraphics.pose().translate(-pivotX, -pivotY, 0);
        guiGraphics.blit(this.getActiveTexture(), 0, 0, 0, 0, this.width, this.height, this.width, this.height);
        guiGraphics.pose().popPose();
    }

    @Override
    public IClickPointElement copy() {
        return new ImageElement(this);
    }

    @Override
    public MapCodec<? extends IClickPointElement> getTypeCodec() {
        return ClickPointRegistries.IMAGE.get();
    }

    @Override
    public ResourceLocation getType() {
        return ClickPointRegistries.IMAGE.getId();
    }
}