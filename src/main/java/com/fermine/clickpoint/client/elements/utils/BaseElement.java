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
    protected List<Keyframe> keyframes = new ArrayList<>();
    protected long animationStartTime = -1;
    protected boolean looping = true;
    protected boolean isBeingDragged = false;
    protected boolean controllable = false;
    protected boolean focused = false;
    protected float moveSpeed = 2.0f;
    protected String command = ""; // Injected universally!

    public record AnimationState(double x, double y, float scale, float rotation) {}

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
        this.keyframes = new ArrayList<>(other.keyframes);
        this.animationStartTime = other.animationStartTime;
        this.looping = other.looping;
        this.isBeingDragged = other.isBeingDragged;
        this.controllable = other.controllable;
        this.focused = other.focused;
        this.moveSpeed = other.moveSpeed;
        this.command = other.command;
    }

    public AnimationState getAnimationState(float partialTicks) {
        if (keyframes.isEmpty()) return new AnimationState(this.x, this.y, 1.0f, 0.0f);
        if (animationStartTime == -1) {
            Keyframe first = keyframes.getFirst();
            return new AnimationState(first.x(), first.y(), first.scale(), first.rotation());
        }

        int maxTick = keyframes.getLast().tick();
        if (maxTick == 0) {
            Keyframe first = keyframes.getFirst();
            return new AnimationState(first.x(), first.y(), first.scale(), first.rotation());
        }

        float currentTick = partialTicks;
        if (looping) {
            currentTick = currentTick % maxTick;
        } else if (currentTick >= maxTick) {
            Keyframe last = keyframes.getLast();
            return new AnimationState(last.x(), last.y(), last.scale(), last.rotation());
        }

        Keyframe before = keyframes.getFirst();
        Keyframe after = keyframes.getFirst();
        for (Keyframe k : keyframes) {
            if (k.tick() <= currentTick) before = k;
            if (k.tick() >= currentTick) {
                after = k;
                break;
            }
        }

        if (before == after) return new AnimationState(before.x(), before.y(), before.scale(), before.rotation());

        float progress = Mth.clamp((currentTick - before.tick()) / (float) (after.tick() - before.tick()), 0.0f, 1.0f);
        return new AnimationState(
                Mth.lerp(progress, before.x(), after.x()),
                Mth.lerp(progress, before.y(), after.y()),
                Mth.lerp(progress, before.scale(), after.scale()),
                Mth.lerp(progress, before.rotation(), after.rotation())
        );
    }

    // 3. Implement the master mouseClicked handler
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isMouseOver(mouseX, mouseY)) {
            if (this.command != null && !this.command.isEmpty()) {
                if (net.minecraft.client.Minecraft.getInstance().screen instanceof ClickPointScreen clickScreen) {
                    ResourceLocation elementId = clickScreen.getElementId(this);
                    if (elementId != null) {
                        net.neoforged.neoforge.network.PacketDistributor.sendToServer(
                                new com.fermine.clickpoint.client.packet.ElementClickPayload(clickScreen.getLayoutId(), elementId)
                        );
                    }
                }
                net.minecraft.client.Minecraft.getInstance().getSoundManager().play(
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
    public void setTexture(ResourceLocation texture) { this.texture = texture; }
    public List<Keyframe> getKeyframes() { return this.keyframes; }
    public void resetAnimation(long gameTime) { this.animationStartTime = gameTime; }
    public boolean isControllable() { return this.controllable; }
    public void setControllable(boolean controllable) { this.controllable = controllable; }
    public boolean isFocused() { return this.focused; }
    public void setFocused(boolean focused) { this.focused = focused; }
    public boolean isDragging() { return this.isBeingDragged; }
    public void setDragging(boolean dragging) { this.isBeingDragged = dragging; }
    public String getCommand() { return this.command; }
    public void setCommand(String command) { this.command = command; }
    public int getAnimatedX(float ticks) {
        return (int) this.getAnimationState(ticks).x();
    }
    public int getAnimatedY(float ticks) {
        return (int) this.getAnimationState(ticks).y();
    }

    public boolean collidesWith(BaseElement other) {
        return this.x < other.x + other.width && this.x + this.width > other.x &&
                this.y < other.y + other.height && this.y + this.height > other.y;
    }

    public boolean handleKeyPressed(int keyCode, int scanCode, int modifiers) {
        if (!controllable || !focused) return false;
        return switch (keyCode) {
            case 87, 265 -> { this.y -= (int) moveSpeed; yield true; }
            case 83, 264 -> { this.y += (int) moveSpeed; yield true; }
            case 65, 263 -> { this.x -= (int) moveSpeed; yield true; }
            case 68, 262 -> { this.x += (int) moveSpeed; yield true; }
            default -> false;
        };
    }
}