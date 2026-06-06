package com.fermine.clickpoint;

import com.fermine.clickpoint.api.command.ClickPointClientCommand;
import com.fermine.clickpoint.client.layout.ElementLoader;
import com.fermine.clickpoint.client.layout.SceneLoader;
import com.fermine.clickpoint.client.packet.ElementClickPayload;
import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(ClickPoint.MODID)
public class ClickPoint {
    public static final String MODID = "clickpoint";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ClickPoint(IEventBus modEventBus) {
        // 1. Register our custom UI Element Registry
        ClickPointRegistries.ELEMENT_TYPES.register(modEventBus);

        // 2. Register this class to the Mod Bus so @SubscribeEvent static methods work
        modEventBus.register(ClickPoint.class);

        // 3. Forge Bus listeners
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);
        NeoForge.EVENT_BUS.register(ClickPointClientCommand.class);

        LOGGER.info("ClickPoint initialized. Ready for data-driven UI chaos.");
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new ElementLoader());
        event.addListener(new SceneLoader());
        LOGGER.info("ClickPoint: Listeners registered to the Data Engine.");
    }

    @SubscribeEvent
    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar("clickpoint");
        registrar.playToServer(
                ElementClickPayload.TYPE,
                ElementClickPayload.STREAM_CODEC,
                ElementClickPayload::handle
        );
    }
}