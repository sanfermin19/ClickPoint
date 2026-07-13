package com.fermine.clickpoint.client.screens;

import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public abstract class ClickPointScreen extends Screen {
    protected final ResourceLocation layoutId;
    protected final Map<ResourceLocation, IClickPointElement> elements = new LinkedHashMap<>();

    protected ClickPointScreen(ResourceLocation layoutId, Component title) {
        super(title);
        this.layoutId = layoutId;
    }

    // Put this back! PlayScreen needs it to ingest layout configurations
    protected ClickPointScreen(ResourceLocation layoutId, Map<ResourceLocation, IClickPointElement> initialElements, Component title) {
        super(title);
        this.layoutId = layoutId;
        if (initialElements != null) {
            this.elements.putAll(initialElements);
        }
    }

    @Override
    public void added() {
        super.added();
        for (IClickPointElement element : elements.values()) {
            if (element instanceof BaseElement be) {
                be.resetAnimation(0);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        List<IClickPointElement> elementList = new ArrayList<>(elements.values());
        for (int i = elementList.size() - 1; i >= 0; i--) {
            IClickPointElement element = elementList.get(i);
            if (element.mouseClicked(mouseX, mouseY, button)) {
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    public ResourceLocation getLayoutId() {
        return this.layoutId;
    }

    public ResourceLocation getElementId(IClickPointElement element) {
        for (Map.Entry<ResourceLocation, IClickPointElement> entry : elements.entrySet()) {
            if (entry.getValue() == element) {
                return entry.getKey();
            }
        }
        return null;
    }

    @SuppressWarnings("unused")
    public boolean overrideElementTexture(ResourceLocation elementId, ResourceLocation newTexture) {
        IClickPointElement element = this.elements.get(elementId);
        if (element instanceof BaseElement base) {
            base.overrideTexture(newTexture);
            return true;
        }
        return false;
    }

    @SuppressWarnings("unused")
    public boolean swapElement(ResourceLocation elementId, IClickPointElement newElement) {
        if (this.elements.containsKey(elementId)) {
            IClickPointElement old = this.elements.get(elementId);
            newElement.setPosition(old.getX(), old.getY());

            this.elements.put(elementId, newElement);
            if (newElement instanceof BaseElement be) {
                be.resetAnimation(0);
            }
            return true;
        }
        return false;
    }

    public Map<ResourceLocation, IClickPointElement> getElements() {
        return this.elements;
    }
}