package com.fermine.clickpoint.client.layout;

import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import net.minecraft.resources.ResourceLocation;
import java.util.HashMap;
import java.util.Map;

public class UiRegistry {
    public static final Map<ResourceLocation, IClickPointElement> ELEMENTS = new HashMap<>();
    public static final Map<ResourceLocation, UiLayout> SCENES = new HashMap<>();
}