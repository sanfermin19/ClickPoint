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

public class TextElement extends BaseElement {
    public static final MapCodec<TextElement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            Codec.INT.fieldOf("x").forGetter(BaseElement::getX),
            Codec.INT.fieldOf("y").forGetter(BaseElement::getY),
            Codec.STRING.fieldOf("text").forGetter(TextElement::getText),
            Codec.INT.fieldOf("color").forGetter(TextElement::getColor),
            Codec.BOOL.optionalFieldOf("shadow", true).forGetter(e -> e.shadow),
            Keyframe.CODEC.listOf().optionalFieldOf("keyframes", List.of()).forGetter(BaseElement::getKeyframes),
            Codec.STRING.optionalFieldOf("command", "").forGetter(BaseElement::getCommand)
    ).apply(inst, TextElement::new));

    private String text;
    private int color;
    private final boolean shadow;

    public TextElement(int x, int y, String text, int color, boolean shadow, List<Keyframe> keyframes, String command) {
        super(x, y, Minecraft.getInstance().font.width(text), 9, ResourceLocation.fromNamespaceAndPath("clickpoint", "textures/gui/blank.png"));
        this.text = text;
        this.color = color;
        this.shadow = shadow;
        this.keyframes.addAll(keyframes);
        this.command = command;
    }

    protected TextElement(TextElement other) {
        super(other);
        this.text = other.text;
        this.color = other.color;
        this.shadow = other.shadow;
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

        // Fix: Use separate horizontal and vertical multipliers for text squash/stretch
        if (state.scaleX() != 1.0f || state.scaleY() != 1.0f) {
            guiGraphics.pose().scale(state.scaleX(), state.scaleY(), 1.0f);
        }

        guiGraphics.pose().translate(-pivotX, -pivotY, 0);
        guiGraphics.drawString(Minecraft.getInstance().font, this.text, 0, 0, this.color, this.shadow);
        guiGraphics.pose().popPose();
    }

    public String getText() { return this.text; }
    public void setText(String newText) {
        this.text = newText;
        this.width = Minecraft.getInstance().font.width(newText);
    }

    public int getColor() { return this.color; }
    public void setColor(int color) { this.color = color; }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return mouseX >= this.x - 2 && mouseX <= this.x + this.width + 2 &&
                mouseY >= this.y - 2 && mouseY <= this.y + this.height + 2;
    }

    @Override
    public IClickPointElement copy() {
        return new TextElement(this);
    }

    @Override
    public MapCodec<? extends IClickPointElement> getTypeCodec() {
        return ClickPointRegistries.TEXT.get();
    }

    @Override
    public ResourceLocation getType() {
        return ClickPointRegistries.TEXT.getId();
    }
}