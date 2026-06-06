package com.fermine.clickpoint.server.registry;

import com.fermine.clickpoint.client.elements.elements.*;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.RegistryBuilder;

public class ClickPointRegistries {
    public static final String MODID = "clickpoint";

    public static final ResourceKey<Registry<MapCodec<? extends IClickPointElement>>> UI_ELEMENT_KEY =
            ResourceKey.createRegistryKey(ResourceLocation.fromNamespaceAndPath(MODID, "ui_elements"));

    public static final DeferredRegister<MapCodec<? extends IClickPointElement>> ELEMENT_TYPES =
            DeferredRegister.create(UI_ELEMENT_KEY, MODID);

    public static final Registry<MapCodec<? extends IClickPointElement>> REGISTRY =
            ELEMENT_TYPES.makeRegistry(builder -> new RegistryBuilder<>(UI_ELEMENT_KEY));

    // --- REGISTER THE IMAGE ELEMENT HERE ---
    public static final DeferredHolder<MapCodec<? extends IClickPointElement>, MapCodec<ImageElement>> IMAGE =
            ELEMENT_TYPES.register("image", () -> ImageElement.CODEC);

    public static final DeferredHolder<MapCodec<? extends IClickPointElement>, MapCodec<TextElement>> TEXT =
            ELEMENT_TYPES.register("text", () -> TextElement.CODEC);

    public static final DeferredHolder<MapCodec<? extends IClickPointElement>, MapCodec<SpriteElement>> SPRITE =
            ELEMENT_TYPES.register("sprite", () -> SpriteElement.CODEC);

    public static final DeferredHolder<MapCodec<? extends IClickPointElement>, MapCodec<GifElement>> GIF =
            ELEMENT_TYPES.register("gif", () -> GifElement.CODEC);
}