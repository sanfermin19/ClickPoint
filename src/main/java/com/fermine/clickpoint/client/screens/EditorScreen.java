package com.fermine.clickpoint.client.screens;

import com.fermine.clickpoint.ClickPoint;
import com.fermine.clickpoint.client.animation.Keyframe;
import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.client.layout.UiLayout;
import com.fermine.clickpoint.client.layout.UiRegistry;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.lwjgl.glfw.GLFW;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Map;

public class EditorScreen extends ClickPointScreen {
    private static final int SIDEBAR_WIDTH = 120;
    private static final int TIMELINE_HEIGHT = 40;
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private IClickPointElement draggedElement = null;
    private IClickPointElement selectedElement = null;
    private double dragOffsetX, dragOffsetY;

    // Animation State
    private boolean isPlaying = false;
    private int currentTick = 0;
    private final int maxTicks = 100;

    public int getCurrentTick() { return this.currentTick; }
    public boolean isPlaying() { return this.isPlaying; }

    public EditorScreen(ResourceLocation layoutId) {
        super(layoutId, Component.literal("ClickPoint Editor - " + layoutId.toString()));

        // Populate the base element registry from the global registry system upon initialization
        UiLayout original = UiRegistry.SCENES.get(layoutId);
        if (original != null) {
            original.elements().forEach((id, element) ->
                    this.elements.put(ResourceLocation.parse(id), element)
            );
        }
    }

    @Override
    protected void init() {
        int sidebarX = this.width - SIDEBAR_WIDTH;

        this.addRenderableWidget(Button.builder(Component.literal("Export"), b -> exportToFile())
                .bounds(sidebarX + 5, this.height - 25, SIDEBAR_WIDTH - 10, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal(isPlaying ? "Pause" : "Play"), b -> {
                    isPlaying = !isPlaying;
                    b.setMessage(Component.literal(isPlaying ? "Pause" : "Play"));
                })
                .bounds(5, this.height - TIMELINE_HEIGHT + 5, 50, 20)
                .build());

        this.addRenderableWidget(Button.builder(Component.literal("Reset to Default"), b -> resetToOriginal())
                .bounds(sidebarX + 5, this.height - 50, SIDEBAR_WIDTH - 10, 20)
                .build());
    }

    @Override
    public void tick() {
        super.tick();
        if (isPlaying) {
            currentTick = (currentTick + 1) % maxTicks;
        }
    }

    private void exportToFile() {
        Map<String, IClickPointElement> exportMap = new java.util.LinkedHashMap<>();
        this.elements.forEach((id, element) -> exportMap.put(id.getPath(), element));

        UiLayout layout = new UiLayout(exportMap);
        UiLayout.CODEC.encodeStart(JsonOps.INSTANCE, layout)
                .resultOrPartial(err -> ClickPoint.LOGGER.error("Export failed: {}", err))
                .ifPresent(json -> {
                    try {
                        Path path = Minecraft.getInstance().gameDirectory.toPath()
                                .resolve("config/clickpoint/exported_layouts")
                                .resolve(layoutId.getPath() + ".json");
                        Files.createDirectories(path.getParent());
                        Files.writeString(path, GSON.toJson(json));
                        Minecraft.getInstance().gui.getChat().addMessage(Component.literal("§6[ClickPoint]§a Saved!"));
                    } catch (Exception e) {
                        ClickPoint.LOGGER.error("Failed to write export file", e);
                    }
                });
    }

    @Override
    public void render(@NotNull GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        // Skips custom keyboard layout intercept filtering logic but executes standard background rendering
        super.render(gui, mouseX, mouseY, partialTick);

        float visualTick = currentTick + (isPlaying ? partialTick : 0);
        DeltaTracker editorTracker = new CustomDeltaTracker(isPlaying ? partialTick : 0);

        for (IClickPointElement element : this.elements.values()) {
            int drawX = element.getX();
            int drawY = element.getY();

            if (element instanceof BaseElement be) {
                drawX = be.getAnimatedX(visualTick);
                drawY = be.getAnimatedY(visualTick);
            }

            element.render(gui, mouseX, mouseY, editorTracker);

            if (element == selectedElement) {
                gui.renderOutline(drawX - 1, drawY - 1, element.getWidth() + 2, element.getHeight() + 2, 0xFFFFFFFF);
                if (element instanceof BaseElement be) {
                    renderPath(gui, be);
                }
            } else if (element.isMouseOver(mouseX, mouseY)) {
                gui.renderOutline(drawX - 1, drawY - 1, element.getWidth() + 2, element.getHeight() + 2, 0xAAFFFFFF);
            }
        }

        renderSidebar(gui);
        renderTimeline(gui);
    }

    private void renderSidebar(GuiGraphics gui) {
        int sidebarX = this.width - SIDEBAR_WIDTH;
        gui.fill(sidebarX, 0, this.width, this.height - TIMELINE_HEIGHT, 0xAA000000);
        gui.drawString(this.font, "Elements:", sidebarX + 5, 5, 0xFFFFFF);

        int y = 20;
        for (Map.Entry<ResourceLocation, IClickPointElement> entry : this.elements.entrySet()) {
            int color = (entry.getValue() == selectedElement) ? 0xFFFFCC00 : 0xAAAAAA;
            gui.drawString(this.font, entry.getKey().getPath(), sidebarX + 10, y, color);
            y += 12;
        }
    }

    private void renderTimeline(GuiGraphics gui) {
        int ty = this.height - TIMELINE_HEIGHT;
        gui.fill(0, ty, this.width, this.height, 0xDD111111);
        gui.renderOutline(0, ty, this.width, 1, 0xFF444444);

        int trackX = 60;
        int trackW = this.width - SIDEBAR_WIDTH - 70;
        gui.fill(trackX, ty + 18, trackX + trackW, ty + 22, 0xFF333333);

        float progress = (float) currentTick / maxTicks;
        int handleX = trackX + (int)(progress * trackW);
        gui.fill(handleX - 2, ty + 10, handleX + 2, ty + 30, 0xFFFF0000);

        gui.drawString(this.font, "Tick: " + currentTick, trackX, ty + 5, 0xAAAAAA);
    }

    private void renderPath(GuiGraphics gui, BaseElement be) {
        java.util.List<Keyframe> kfs = be.getKeyframes();
        if (kfs.isEmpty()) return;

        for (int i = 0; i < kfs.size(); i++) {
            Keyframe currentKf = kfs.get(i);
            int dotColor = (currentKf.tick() == currentTick) ? 0xFFFFFF00 : 0xFF00FFFF;
            gui.fill(currentKf.x() - 1, currentKf.y() - 1, currentKf.x() + 2, currentKf.y() + 2, dotColor);

            if (i < kfs.size() - 1) {
                Keyframe nextKf = kfs.get(i + 1);
                drawPathLine(gui, currentKf.x(), currentKf.y(), nextKf.x(), nextKf.y(), 0x4400FFFF);
            }
        }
    }

    private void drawPathLine(GuiGraphics gui, int x1, int y1, int x2, int y2, int color) {
        gui.fill(x1, y1, x2, y1 + 1, color);
        gui.fill(x2, y1, x2 + 1, y2, color);
    }

    private void resetToOriginal() {
        UiLayout original = UiRegistry.SCENES.get(this.layoutId);
        if (original != null) {
            this.elements.clear();
            original.elements().forEach((id, element) -> {
                this.elements.put(ResourceLocation.parse(id), element);
                if (element instanceof BaseElement be) {
                    be.resetAnimation(0);
                }
            });
            this.currentTick = 0;
            this.isPlaying = false;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int ty = this.height - TIMELINE_HEIGHT;
        int trackX = 60;
        int trackW = this.width - SIDEBAR_WIDTH - 70;

        if (mouseY > ty && mouseX > trackX && mouseX < trackX + trackW) {
            float pct = (float)(mouseX - trackX) / trackW;
            this.currentTick = (int)(pct * maxTicks);
            return true;
        }

        if (button == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            java.util.List<ResourceLocation> keys = new ArrayList<>(this.elements.keySet());
            for (int i = keys.size() - 1; i >= 0; i--) {
                IClickPointElement element = this.elements.get(keys.get(i));
                if (element.isMouseOver(mouseX, mouseY)) {
                    this.selectedElement = element;
                    this.draggedElement = element;
                    if (element instanceof BaseElement be) {
                        be.setDragging(true);
                        this.dragOffsetX = mouseX - be.getAnimatedX(currentTick);
                        this.dragOffsetY = mouseY - be.getAnimatedY(currentTick);
                    }
                    return true;
                }
            }
            this.selectedElement = null;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (this.draggedElement instanceof BaseElement be) {
            int newX = (int)(mouseX - dragOffsetX);
            int newY = (int)(mouseY - dragOffsetY);

            be.setPosition(newX, newY);

            if (!isPlaying) {
                be.getKeyframes().removeIf(k -> k.tick() == currentTick);
                be.getKeyframes().add(new Keyframe(currentTick, newX, newY, 1.0f, 0.0f));
                be.getKeyframes().sort(java.util.Comparator.comparingInt(Keyframe::tick));
            }
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.draggedElement instanceof BaseElement be) {
            be.setDragging(false);
        }
        this.draggedElement = null;
        return super.mouseReleased(mouseX, mouseY, button);
    }

    public static class CustomDeltaTracker implements DeltaTracker {
        private final float delta;
        public CustomDeltaTracker(float delta) { this.delta = delta; }

        @Override public float getGameTimeDeltaTicks() { return delta; }
        @Override public float getRealtimeDeltaTicks() { return delta; }
        @Override public float getGameTimeDeltaPartialTick(boolean b) { return delta; }
        public float getPausedTickDelta() { return 0; }
    }
}