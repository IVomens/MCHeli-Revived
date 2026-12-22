package com.ivomens.mcheli.world.uavstation.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.Optional;
import java.util.UUID;

/**
 * Heartbeat from an open UAV station screen naming the paired UAV the player previews, so the server
 * streams that UAV's terrain for the camera feed. Empty when the preview stops; the server also expires
 * the preview shortly after the heartbeats stop.
 */
public record UavPreviewMessage(Optional<UUID> uavId) implements ServerboundMessage {

    private static final WireCodec<UavPreviewMessage> CODEC = WireCodec.composite(
            WireCodec.optional(WireCodec.UUID), UavPreviewMessage::uavId,
            UavPreviewMessage::new);

    public static final MessageType<UavPreviewMessage> TYPE = MessageType.serverbound("wingman/uav_preview", CODEC);

    @Override
    public MessageType<UavPreviewMessage> messageType() {
        return TYPE;
    }
}
