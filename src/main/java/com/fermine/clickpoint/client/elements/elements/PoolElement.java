package com.fermine.clickpoint.client.elements.elements;

import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.client.layout.ElementPool;
import com.fermine.clickpoint.client.layout.PoolLoader;
import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class PoolElement extends BaseElement {
    private final ResourceLocation poolLocation;
    private BaseElement resolvedElement = null;

    public static final MapCodec<PoolElement> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            ResourceLocation.CODEC.fieldOf("pool_id").forGetter(PoolElement::getPoolLocation)
    ).apply(inst, PoolElement::new));

    public PoolElement(ResourceLocation poolLocation) {
        super(0, 0, 0, 0, ResourceLocation.fromNamespaceAndPath("clickpoint", "textures/gui/blank.png"));
        this.poolLocation = poolLocation;
    }

    protected PoolElement(PoolElement other) {
        super(other);
        this.poolLocation = other.poolLocation;
        if (other.resolvedElement != null) {
            this.resolvedElement = (BaseElement) other.resolvedElement.copy();
        }
    }

    public ResourceLocation getPoolLocation() {
        return this.poolLocation;
    }

    public BaseElement getResolvedElement() {
        resolve();
        return this.resolvedElement;
    }

    private void resolve() {
        if (this.resolvedElement == null) {
            ElementPool pool = PoolLoader.POOLS.get(this.poolLocation);
            if (pool != null) {
                IClickPointElement picked = pool.getRandomElement();
                if (picked instanceof BaseElement base) {
                    this.resolvedElement = base;
                    this.resolvedElement.setPosition(this.x, this.y);
                }
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, DeltaTracker deltaTracker) {
        resolve();
        if (this.resolvedElement != null) {
            this.resolvedElement.render(guiGraphics, mouseX, mouseY, deltaTracker);
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        resolve();
        return this.resolvedElement != null && this.resolvedElement.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        resolve();
        return this.resolvedElement != null && this.resolvedElement.isMouseOver(mouseX, mouseY);
    }

    @Override
    public @NotNull IClickPointElement copy() {
        return new PoolElement(this);
    }

    @Override
    public int getX() {
        resolve();
        return this.resolvedElement != null ? this.resolvedElement.getX() : this.x;
    }

    @Override
    public int getY() {
        resolve();
        return this.resolvedElement != null ? this.resolvedElement.getY() : this.y;
    }

    @Override
    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
        if (this.resolvedElement != null) {
            this.resolvedElement.setPosition(x, y);
        }
    }

    @Override
    public int getWidth() {
        resolve();
        return this.resolvedElement != null ? this.resolvedElement.getWidth() : 0;
    }

    @Override
    public int getHeight() {
        resolve();
        return this.resolvedElement != null ? this.resolvedElement.getHeight() : 0;
    }

    @Override
    public ResourceLocation getActiveTexture() {
        resolve();
        return this.resolvedElement != null ? this.resolvedElement.getActiveTexture() : super.getActiveTexture();
    }

    @Override
    public void overrideTexture(ResourceLocation newTexture) {
        resolve();
        if (this.resolvedElement != null) {
            this.resolvedElement.overrideTexture(newTexture);
        } else {
            super.overrideTexture(newTexture);
        }
    }

    @Override
    public String getCommand() {
        resolve();
        return this.resolvedElement != null ? this.resolvedElement.getCommand() : super.getCommand();
    }

    @Override
    public @NotNull ResourceLocation getType() {
        return ResourceLocation.fromNamespaceAndPath(ClickPointRegistries.MODID, "pool");
    }

    @Override
    public @NotNull MapCodec<? extends IClickPointElement> getTypeCodec() {
        return ClickPointRegistries.POOL.get();
    }
}