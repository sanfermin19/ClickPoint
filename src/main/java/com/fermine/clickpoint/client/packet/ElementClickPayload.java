package com.fermine.clickpoint.client.packet;

import com.fermine.clickpoint.client.elements.utils.BaseElement;
import com.fermine.clickpoint.client.elements.utils.IClickPointElement;
import com.fermine.clickpoint.client.layout.UiLayout;
import com.fermine.clickpoint.client.layout.UiRegistry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record ElementClickPayload(ResourceLocation layoutId, ResourceLocation elementId) implements CustomPacketPayload {
    public static final Type<ElementClickPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("clickpoint", "element_click"));

    public static final StreamCodec<ByteBuf, ElementClickPayload> STREAM_CODEC = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, ElementClickPayload::layoutId,
            ResourceLocation.STREAM_CODEC, ElementClickPayload::elementId,
            ElementClickPayload::new
    );

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            var player = context.player();
            var server = player.getServer();
            if (server == null) return;

            // Secure lookup from Server Authoritative configurations
            UiLayout layout = UiRegistry.SCENES.get(this.layoutId);
            if (layout == null) return;

            // Element keys are registered using short paths
            String elementShortKey = this.elementId.getPath();
            IClickPointElement element = layout.elements().get(elementShortKey);

            if (element instanceof BaseElement be) {
                String command = be.getCommand();
                if (command != null && !command.isEmpty()) {
                    server.getCommands().performPrefixedCommand(
                            server.createCommandSourceStack().withPermission(4),
                            command
                    );
                }
            }
        });
    }
}