package com.fermine.clickpoint.api.command;

import com.fermine.clickpoint.ClickPoint;
import com.fermine.clickpoint.client.screens.EditorScreen;
import com.fermine.clickpoint.client.screens.PlayScreen;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.client.layout.UiLayout;
import com.fermine.clickpoint.client.layout.UiRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.RegisterClientCommandsEvent;

import java.util.LinkedHashMap;
import java.util.Map;

public class ClickPointClientCommand {

    @SubscribeEvent
    public static void onRegisterClientCommands(RegisterClientCommandsEvent event) {
        var layoutArg = Commands.argument("layout", ResourceLocationArgument.id())
                .suggests((context, builder) -> SharedSuggestionProvider.suggestResource(UiRegistry.SCENES.keySet(), builder));

        event.getDispatcher().register(
                Commands.literal("clickpoint")
                        .then(Commands.literal("edit")
                                .then(layoutArg.executes(context -> {
                                    ResourceLocation id = ResourceLocationArgument.getId(context, "layout");
                                    openGui(id, true);
                                    return 1;
                                }))
                        )
                        .then(Commands.literal("open")
                                .then(layoutArg.executes(context -> {
                                    ResourceLocation id = ResourceLocationArgument.getId(context, "layout");
                                    openGui(id, false);
                                    return 1;
                                }))
                        )
        );
    }

    private static void openGui(ResourceLocation layoutId, boolean editMode) {
        // 1. Pull the Layout from the Registry
        UiLayout layout = UiRegistry.SCENES.get(layoutId);

        if (layout == null) {
            ClickPoint.LOGGER.error("Layout '{}' not found in UiRegistry.SCENES!", layoutId);
            return;
        }

        // 2. Prepare the map for the Screen (Converting String keys to ResourceLocations)
        Map<ResourceLocation, IClickPointElement> activeElements = new LinkedHashMap<>();
        layout.elements().forEach((name, element) -> {
            ResourceLocation elementId = ResourceLocation.fromNamespaceAndPath(layoutId.getNamespace(), name);
            activeElements.put(elementId, element);
        });

        // 3. Thread-safe screen opening using clean object instantiation
        Minecraft.getInstance().tell(() -> {
            if (editMode) {
                // Instantiating the editor directly copies registry data inside its new constructor setup
                Minecraft.getInstance().setScreen(new EditorScreen(layoutId));
                ClickPoint.LOGGER.info("Editor opened: {} ({} elements)", layoutId, activeElements.size());
            } else {
                // Pass the local map cleanly to the PlayScreen constructor
                Minecraft.getInstance().setScreen(new PlayScreen(layoutId, activeElements));
                ClickPoint.LOGGER.info("PlayScreen opened: {}", layoutId);
            }
        });
    }
}