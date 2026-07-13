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
import java.util.HashMap;
import java.util.Map;

public class PoolLoader extends SimpleJsonResourceReloadListener {
    private static final Gson GSON = new Gson();
    public static final Map<ResourceLocation, ElementPool> POOLS = new HashMap<>();

    public PoolLoader() {
        super(GSON, "pool");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> objectMap, @NotNull ResourceManager rm, @NotNull ProfilerFiller pf) {
        POOLS.clear();
        objectMap.forEach((location, json) -> ElementPool.CODEC.parse(JsonOps.INSTANCE, json)
                .resultOrPartial(err -> ClickPoint.LOGGER.error("[ClickPoint] Failed to parse Pool {}: {}", location, err))
                .ifPresent(pool -> {
                    POOLS.put(location, pool);
                    ClickPoint.LOGGER.info("[ClickPoint] Loaded Element Pool: {}", location);
                }));
    }
}