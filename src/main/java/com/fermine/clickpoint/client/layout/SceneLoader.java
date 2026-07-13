package com.fermine.clickpoint.client.layout;

import com.fermine.clickpoint.ClickPoint;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class SceneLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();

    public SceneLoader() {
        super(GSON, "layouts");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectMap, @NotNull ResourceManager rm, @NotNull ProfilerFiller pf) {
        UiRegistry.SCENES.clear();

        objectMap.forEach((location, json) -> UiLayout.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(err -> ClickPoint.LOGGER.error("[ClickPoint] Failed to parse Scene Layout {}: {}", location, err))
                .ifPresent(layout -> {
                    UiRegistry.SCENES.put(location, layout);
                    ClickPoint.LOGGER.info("[ClickPoint] Loaded Scene Layout: {}", location);
                }));
    }
}