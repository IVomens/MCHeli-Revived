package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** Sends a wingman along a saved mission route. */
public record AssignMissionMessage(UUID wingmanId, String routeName) implements ServerboundMessage {

    private static final WireCodec<AssignMissionMessage> CODEC = WireCodec.composite(
            WireCodec.UUID, AssignMissionMessage::wingmanId,
            WingmanCodecs.NAME, AssignMissionMessage::routeName,
            AssignMissionMessage::new);

    public static final MessageType<AssignMissionMessage> TYPE =
            MessageType.serverbound("wingman/assign_mission", CODEC);

    @Override
    public MessageType<AssignMissionMessage> messageType() {
        return TYPE;
    }
}
