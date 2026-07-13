package com.fermine.clickpoint.client.elements.utils;

import com.fermine.clickpoint.client.animation.Keyframe;
import com.fermine.clickpoint.client.screens.ClickPointScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

import java.util.ArrayList;
import java.util.List;

public abstract class BaseElement implements IClickPointElement {
    protected int x;
    protected int y;
    protected int width;
    protected int height;
    protected ResourceLocation texture;
    protected ResourceLocation textureOverride = null;
    protected List<Keyframe> keyframes = new ArrayList<>();
    protected long animationStartTime = -1;
    protected boolean looping = true;
    protected boolean isBeingDragged = false;
    protected String command = "";

    public record AnimationState(double x, double y, float scaleX, float scaleY, float rotation) {}

    public BaseElement(int x, int y, int width, int height, ResourceLocation texture) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.texture = texture;
    }

    protected BaseElement(BaseElement other) {
        this.x = other.x;
        this.y = other.y;
        this.width = other.width;
        this.height = other.height;
        this.texture = other.texture;
        this.textureOverride = other.textureOverride;
        this.keyframes = new ArrayList<>(other.keyframes);
        this.animationStartTime = other.animationStartTime;
        this.looping = other.looping;
        this.isBeingDragged = other.isBeingDragged;
        this.command = other.command;
    }

    public AnimationState getAnimationState(float partialTicks) {
        if (keyframes.isEmpty()) return new AnimationState(this.x, this.y, 1.0f, 1.0f, 0.0f); //[cite: 7]

        // Get absolute game ticks (fallback to system time if level hasn't loaded yet)
        long gameTime = net.minecraft.client.Minecraft.getInstance().level != null
                ? net.minecraft.client.Minecraft.getInstance().level.getGameTime()
                : System.currentTimeMillis() / 50L; //[cite: 3, 7]

        // Initialize animation start time on its very first render pass
        if (animationStartTime == -1) { //[cite: 7]
            animationStartTime = gameTime;
        }

        int maxTick = keyframes.getLast().tick(); //[cite: 7]
        if (maxTick == 0) { //[cite: 7]
            Keyframe first = keyframes.getFirst(); //[cite: 7]
            return new AnimationState(first.x(), first.y(), first.scaleX(), first.scaleY(), first.rotation()); //[cite: 7]
        }

        // FIX: Calculate real, accumulated floating ticks rather than freezing between 0 and 1
        float currentTick = (float) (gameTime - animationStartTime) + partialTicks; //[cite: 7]

        if (looping) { //[cite: 7]
            currentTick = currentTick % maxTick; //[cite: 7]
        } else if (currentTick >= maxTick) { //[cite: 7]
            Keyframe last = keyframes.getLast(); //[cite: 7]
            return new AnimationState(last.x(), last.y(), last.scaleX(), last.scaleY(), last.rotation()); //[cite: 7]
        }

        Keyframe before = keyframes.getFirst(); //[cite: 7]
        Keyframe after = keyframes.getFirst(); //[cite: 7]
        for (Keyframe k : keyframes) { //[cite: 7]
            if (k.tick() <= currentTick) before = k; //[cite: 7]
            if (k.tick() >= currentTick) { //[cite: 7]
                after = k; //[cite: 7]
                break; //[cite: 7]
            }
        }

        if (before == after) return new AnimationState(before.x(), before.y(), before.scaleX(), before.scaleY(), before.rotation()); //[cite: 7]

        float progress = Mth.clamp((currentTick - before.tick()) / (float) (after.tick() - before.tick()), 0.0f, 1.0f); //[cite: 7]
        return new AnimationState( //[cite: 7]
                Mth.lerp(progress, before.x(), after.x()), //[cite: 7]
                Mth.lerp(progress, before.y(), after.y()), //[cite: 7]
                Mth.lerp(progress, before.scaleX(), after.scaleX()), //[cite: 7]
                Mth.lerp(progress, before.scaleY(), after.scaleY()), //[cite: 7]
                Mth.lerp(progress, before.rotation(), after.rotation()) //[cite: 7]
        ); //[cite: 7]
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isMouseOver(mouseX, mouseY)) {
            if (this.command != null && !this.command.isEmpty()) {
                net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();

                if (mc.screen instanceof ClickPointScreen clickScreen) {
                    ResourceLocation elementId = clickScreen.getElementId(this);
                    if (elementId != null) {


                        if (this.command.startsWith("clickpoint ") || this.command.startsWith("/clickpoint ")) {
                            String cleanCommand = this.command.startsWith("/") ? this.command.substring(1) : this.command;
                            if (mc.player != null) {
                                mc.player.connection.sendCommand(cleanCommand);
                            }
                        } else {
                            net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                                    new com.fermine.clickpoint.client.packet.ElementClickPayload(clickScreen.getLayoutId(), elementId)
                            );
                        }

                    }
                }

                mc.getSoundManager().play(
                        net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F)
                );
                return true;
            }
        }
        return false;
    }

    @Override public int getX() { return this.x; }
    @Override public int getY() { return this.y; }
    @Override public void setPosition(int x, int y) { this.x = x; this.y = y; }
    @Override public int getWidth() { return this.width; }
    @Override public int getHeight() { return this.height; }

    public ResourceLocation getTexture() { return this.texture; }

    @SuppressWarnings("unused")
    public void setTexture(ResourceLocation texture) { this.texture = texture; }

    public ResourceLocation getActiveTexture() {
        return this.textureOverride != null ? this.textureOverride : this.texture;
    }

    public void overrideTexture(ResourceLocation newTexture) {
        this.textureOverride = newTexture;
    }

    public List<Keyframe> getKeyframes() { return this.keyframes; }
    public void resetAnimation(long gameTime) { this.animationStartTime = gameTime; }

    public void setDragging(boolean dragging) { this.isBeingDragged = dragging; }

    public String getCommand() { return this.command; }
}