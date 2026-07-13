package com.fermine.clickpoint;

import com.fermine.clickpoint.api.command.ClickPointClientCommand;
import com.fermine.clickpoint.client.layout.ElementLoader;
import com.fermine.clickpoint.client.layout.PoolLoader;
import com.fermine.clickpoint.client.layout.SceneLoader;
import com.fermine.clickpoint.client.packet.ElementClickPayload;
import com.fermine.clickpoint.server.registry.ClickPointRegistries;
import com.mojang.logging.LogUtils;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod(ClickPoint.MODID)
public class ClickPoint {
    public static final String MODID = "clickpoint";
    public static final Logger LOGGER = LogUtils.getLogger();

    public ClickPoint(IEventBus modEventBus) {
        // 1. Register our custom UI Element Registry (Mod Bus)
        ClickPointRegistries.ELEMENT_TYPES.register(modEventBus);

        // 2. Register this class instance to the Mod Bus for network packets
        modEventBus.register(this);

        // 3. Register reload listeners to the global game Forge Bus
        NeoForge.EVENT_BUS.addListener(this::onAddReloadListeners);

        // Fix: Use an inline listener delegate to cleanly redirect the command assignment
        // without reflection lookup crashes!
        NeoForge.EVENT_BUS.addListener(RegisterClientCommandsEvent.class, ClickPointClientCommand::onRegisterClientCommands);

        LOGGER.info("ClickPoint initialized successfully.");
    }

    private void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new ElementLoader());
        event.addListener(new SceneLoader());
        event.addListener(new PoolLoader());
        LOGGER.info("ClickPoint: Bound asset loaders to the NeoForge data stream pipeline.");
    }

    @SubscribeEvent
    public void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(MODID);
        registrar.playToServer(
                ElementClickPayload.TYPE,
                ElementClickPayload.STREAM_CODEC,
                ElementClickPayload::handle
        );
    }
}