package com.fermine.clickpoint.client.layout;

import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.jetbrains.annotations.NotNull;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

import java.util.Map;

public class ElementLoader extends SimpleJsonResourceReloadListener {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();

    public ElementLoader() {
        super(GSON, "elements");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectMap, @NotNull ResourceManager rm, @NotNull ProfilerFiller pf) {
        UiRegistry.ELEMENTS.clear();

        objectMap.forEach((location, json) -> {
            IClickPointElement.codec().parse(JsonOps.INSTANCE, json)
                    .resultOrPartial(err -> LOGGER.error("Failed to parse Element Template {}: {}", location, err))
                    .ifPresent(element -> {
                        UiRegistry.ELEMENTS.put(location, element);
                        LOGGER.info("Loaded Element Template: {}", location);
                    });
        });
    }
}