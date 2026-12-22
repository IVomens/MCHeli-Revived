package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** Aborts the mission of one wingman. */
public record AbortMissionMessage(UUID wingmanId) implements ServerboundMessage {

    private static final WireCodec<AbortMissionMessage> CODEC = WireCodec.composite(
            WireCodec.UUID, AbortMissionMessage::wingmanId,
            AbortMissionMessage::new);

    public static final MessageType<AbortMissionMessage> TYPE = MessageType.serverbound("wingman/abort_mission", CODEC);

    @Override
    public MessageType<AbortMissionMessage> messageType() {
        return TYPE;
    }
}
