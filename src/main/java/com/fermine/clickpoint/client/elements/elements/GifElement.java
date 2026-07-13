package com.fermine.clickpoint.client.elements.elements;

import com.fermine.clickpoint.client.animation.Keyframe;
import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.client.utils.GifManager;
import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class GifElement extends BaseElement {
    private final int frameSpeed;

    public static final MapCodec<GifElement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.INT.fieldOf("x").forGetter(BaseElement::getX),
            Codec.INT.fieldOf("y").forGetter(BaseElement::getY),
            Codec.INT.fieldOf("width").forGetter(BaseElement::getWidth),
            Codec.INT.fieldOf("height").forGetter(BaseElement::getHeight),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(BaseElement::getTexture),
            Keyframe.CODEC.listOf().optionalFieldOf("keyframes", List.of()).forGetter(BaseElement::getKeyframes),
            Codec.STRING.optionalFieldOf("command", "").forGetter(BaseElement::getCommand),
            Codec.INT.optionalFieldOf("speed", 1).forGetter(e -> e.frameSpeed)
    ).apply(inst, GifElement::new));

    public GifElement(int x, int y, int width, int height, ResourceLocation texture, List<Keyframe> keyframes, String command, int frameSpeed) {
        super(x, y, width, height, texture);
        this.keyframes.addAll(keyframes);
        this.command = command;
        this.frameSpeed = frameSpeed;
    }

    protected GifElement(GifElement other) {
        super(other);
        this.frameSpeed = other.frameSpeed;
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, DeltaTracker deltaTracker) {
        GifManager.FrameContainer gif = GifManager.getOrLoadGif(this.getActiveTexture());

        if (gif == null || gif.frameCount() <= 0) return;

        AnimationState state = getAnimationState(deltaTracker.getGameTimeDeltaTicks());

        long gameTime = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.getGameTime()
                : System.currentTimeMillis() / 50L;

        int speed = this.frameSpeed <= 0 ? 1 : this.frameSpeed;
        int currentFrameIndex = (int) ((gameTime / speed) % gif.frameCount());

        // Grab the precise standalone frame texture location
        ResourceLocation activeFrameTexture = gif.frameLocations().get(currentFrameIndex);

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate((float) state.x(), (float) state.y(), 0.0F);

        float pivotX = this.width / 2.0F;
        float pivotY = this.height / 2.0F;
        guiGraphics.pose().translate(pivotX, pivotY, 0.0F);

        if (state.rotation() != 0.0F) {
            guiGraphics.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(state.rotation()));
        }

        if (state.scaleX() != 1.0F || state.scaleY() != 1.0F) {
            guiGraphics.pose().scale(state.scaleX(), state.scaleY(), 1.0F);
        }

        guiGraphics.pose().translate(-pivotX, -pivotY, 0.0F);

        // Blit the whole standalone active frame texture directly (U=0, V=0)
        guiGraphics.blit(
                activeFrameTexture,
                0, 0,
                0.0F, 0.0F,
                this.width, this.height,
                this.width, this.height
        );

        guiGraphics.pose().popPose();
    }

    @Override
    public @NotNull IClickPointElement copy() {
        return new GifElement(this);
    }

    @Override
    public @NotNull MapCodec<? extends IClickPointElement> getTypeCodec() {
        return CODEC;
    }

    @Override
    public ResourceLocation getType() {
        return ClickPointRegistries.GIF.getId();
    }
}