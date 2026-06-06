package com.fermine.clickpoint.client.elements.elements;

import com.fermine.clickpoint.client.animation.Keyframe;
import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class SpriteElement extends BaseElement {
    public static final MapCodec<SpriteElement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.INT.fieldOf("x").forGetter(BaseElement::getX),
            Codec.INT.fieldOf("y").forGetter(BaseElement::getY),
            Codec.INT.fieldOf("width").forGetter(BaseElement::getWidth),
            Codec.INT.fieldOf("height").forGetter(BaseElement::getHeight),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(BaseElement::getTexture),
            Codec.INT.fieldOf("frameCount").forGetter(e -> e.frameCount),
            Codec.INT.fieldOf("frameSpeed").forGetter(e -> e.frameSpeed),
            Keyframe.CODEC.listOf().optionalFieldOf("keyframes", List.of()).forGetter(BaseElement::getKeyframes),
            Codec.STRING.optionalFieldOf("command", "").forGetter(BaseElement::getCommand)
    ).apply(inst, SpriteElement::new));

    private final int frameCount;
    private final int frameSpeed;

    public SpriteElement(int x, int y, int width, int height, ResourceLocation texture, int frameCount, int frameSpeed, List<Keyframe> keyframes, String command) {
        super(x, y, width, height, texture);
        this.frameCount = frameCount;
        this.frameSpeed = frameSpeed;
        this.keyframes.addAll(keyframes);
        this.command = command;
    }

    protected SpriteElement(SpriteElement other) {
        super(other);
        this.frameCount = other.frameCount;
        this.frameSpeed = other.frameSpeed;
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
        if (state.scale() != 1.0f) {
            guiGraphics.pose().scale(state.scale(), state.scale(), 1.0f);
        }

        guiGraphics.pose().translate(-pivotX, -pivotY, 0);

        long time = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.getGameTime()
                : System.currentTimeMillis() / 50L;

        int currentFrame = (int) ((time / this.frameSpeed) % this.frameCount);
        int uOffset = currentFrame * this.width;
        int sheetWidth = this.width * this.frameCount;

        guiGraphics.blit(this.texture, 0, 0, uOffset, 0, this.width, this.height, sheetWidth, this.height);
        guiGraphics.pose().popPose();
    }

    @Override
    public IClickPointElement copy() {
        return new SpriteElement(this);
    }

    @Override
    public MapCodec<? extends IClickPointElement> getTypeCodec() {
        return ClickPointRegistries.SPRITE.get();
    }

    @Override
    public ResourceLocation getType() {
        return ClickPointRegistries.SPRITE.getId();
    }
}