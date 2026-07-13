package com.fermine.clickpoint.api.command;

import com.fermine.clickpoint.ClickPoint;
import com.fermine.clickpoint.client.elements.elements.PoolElement;
import com.fermine.clickpoint.client.elements.elements.TextElement;
import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.client.layout.UiLayout;
import com.fermine.clickpoint.client.layout.UiRegistry;
import com.fermine.clickpoint.client.screens.ClickPointScreen;
import com.fermine.clickpoint.client.screens.EditorScreen;
import com.fermine.clickpoint.client.screens.PlayScreen;
import com.mojang.brigadier.arguments.StringArgumentType;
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
                        .then(Commands.literal("update")
                                .then(Commands.argument("element_id", ResourceLocationArgument.id())
                                        .then(Commands.literal("texture")
                                                .then(Commands.argument("updated_texture", ResourceLocationArgument.id())
                                                        .executes(context -> {
                                                            ResourceLocation elementId = ResourceLocationArgument.getId(context, "element_id");
                                                            ResourceLocation textureId = ResourceLocationArgument.getId(context, "updated_texture");
                                                            return executeTextureUpdate(elementId, textureId);
                                                        })
                                                )
                                        )
                                        .then(Commands.literal("text")
                                                .then(Commands.argument("updated_text", StringArgumentType.greedyString())
                                                        .executes(context -> {
                                                            ResourceLocation elementId = ResourceLocationArgument.getId(context, "element_id");
                                                            String newText = StringArgumentType.getString(context, "updated_text");
                                                            return executeTextUpdate(elementId, newText);
                                                        })
                                                )
                                        )
                                )
                        )
        );
    }

    private static void openGui(ResourceLocation layoutId, boolean editMode) {
        UiLayout layout = UiRegistry.SCENES.get(layoutId);

        if (layout == null) {
            ClickPoint.LOGGER.error("Layout '{}' not found in UiRegistry.SCENES!", layoutId);
            return;
        }

        Map<ResourceLocation, IClickPointElement> activeElements = new LinkedHashMap<>();
        layout.getClonedElements().forEach((name, element) -> {
            ResourceLocation elementId = ResourceLocation.fromNamespaceAndPath(layoutId.getNamespace(), name);
            activeElements.put(elementId, element);
        });

        Minecraft.getInstance().tell(() -> {
            if (editMode) {
                Minecraft.getInstance().setScreen(new EditorScreen(layoutId));
                ClickPoint.LOGGER.info("Editor opened: {} ({} elements)", layoutId, activeElements.size());
            } else {
                Minecraft.getInstance().setScreen(new PlayScreen(layoutId, activeElements));
                ClickPoint.LOGGER.info("PlayScreen opened: {}", layoutId);
            }
        });
    }

    private static int executeTextureUpdate(ResourceLocation elementId, ResourceLocation textureId) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ClickPointScreen screen) {
            IClickPointElement element = screen.getElements().get(elementId);

            if (element instanceof PoolElement pool) {
                element = pool.getResolvedElement();
            }

            if (element instanceof BaseElement base) {
                base.overrideTexture(textureId);
                return 1;
            }
        }
        return 0;
    }

    private static int executeTextUpdate(ResourceLocation elementId, String newText) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof ClickPointScreen screen) {
            IClickPointElement element = screen.getElements().get(elementId);

            if (element instanceof PoolElement pool) {
                element = pool.getResolvedElement();
            }

            if (element instanceof TextElement textElement) {
                textElement.setText(newText);
                return 1;
            }
        }
        return 0;
    }
}