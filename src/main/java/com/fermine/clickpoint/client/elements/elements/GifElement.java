package com.fermine.clickpoint.client.elements.elements;

import com.fermine.clickpoint.client.animation.Keyframe;
import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.client.utils.GifManager;
import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;

import java.util.List;

public class GifElement extends BaseElement {

    public static final MapCodec<GifElement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.INT.fieldOf("x").forGetter(BaseElement::getX),
            Codec.INT.fieldOf("y").forGetter(BaseElement::getY),
            Codec.INT.fieldOf("width").forGetter(BaseElement::getWidth),
            Codec.INT.fieldOf("height").forGetter(BaseElement::getHeight),
            ResourceLocation.CODEC.fieldOf("texture").forGetter(BaseElement::getTexture),
            Keyframe.CODEC.listOf().optionalFieldOf("keyframes", List.of()).forGetter(BaseElement::getKeyframes),
            Codec.STRING.optionalFieldOf("command", "").forGetter(BaseElement::getCommand)
    ).apply(inst, GifElement::new));

    public GifElement(int x, int y, int width, int height, ResourceLocation texture, List<Keyframe> keyframes, String command) {
        super(x, y, width, height, texture);
        this.keyframes.addAll(keyframes);
        this.command = command;
    }

    protected GifElement(GifElement other) {
        super(other);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, DeltaTracker deltaTracker) {
        GifManager.GifContainer gif = GifManager.getOrLoadGif(this.texture);

        if (gif == null || gif.frames().isEmpty()) return;

        AnimationState state = getAnimationState(deltaTracker.getGameTimeDeltaTicks());

        long gameTime = Minecraft.getInstance().level != null
                ? Minecraft.getInstance().level.getGameTime()
                : System.currentTimeMillis() / 50L;

        // Loop through frames based on the total count stored inside your record
        // Default tick speed per frame (e.g., 2 ticks per frame = 10 frames per second)
        int frameSpeed = 2;
        int currentFrame = (int) ((gameTime / frameSpeed) % gif.frameCount());

        // Defensive bounds check in case index math goes out of sync
        if (currentFrame >= gif.frames().size()) {
            currentFrame = 0;
        }

        ResourceLocation currentTex = gif.frames().get(currentFrame);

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

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        guiGraphics.blit(currentTex, 0, 0, 0, 0, this.width, this.height, this.width, this.height);
        guiGraphics.pose().popPose();
    }

    @Override
    public IClickPointElement copy() {
        return new GifElement(this);
    }

    @Override
    public MapCodec<? extends IClickPointElement> getTypeCodec() {
        return ClickPointRegistries.GIF.get();
    }

    @Override
    public ResourceLocation getType() {
        return ClickPointRegistries.GIF.getId();
    }
}