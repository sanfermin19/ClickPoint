package com.fermine.clickpoint.client.events;

import com.fermine.clickpoint.client.screens.EditorScreen;
import com.fermine.clickpoint.client.screens.PlayScreen;
import com.fermine.clickpoint.client.utils.GifManager;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = "clickpoint", value = Dist.CLIENT)
public class ClientLifecycleEvents {

    @SubscribeEvent
    public static void onScreenClosed(ScreenEvent.Closing event) {
        if (event.getScreen() instanceof EditorScreen || event.getScreen() instanceof PlayScreen) {
            GifManager.clearCache();
        }
    }
}