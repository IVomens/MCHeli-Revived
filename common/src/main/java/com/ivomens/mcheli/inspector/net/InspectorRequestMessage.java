package com.ivomens.mcheli.inspector.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** An operator's inspector asks for the server's snapshot of a vehicle, at most a few times a second. */
public record InspectorRequestMessage(int entityId) implements ServerboundMessage {

    private static final WireCodec<InspectorRequestMessage> CODEC =
            WireCodec.VAR_INT.mapInt(InspectorRequestMessage::new, InspectorRequestMessage::entityId);

    public static final MessageType<InspectorRequestMessage> TYPE = MessageType.serverbound("inspector/request", CODEC);

    @Override
    public MessageType<InspectorRequestMessage> messageType() {
        return TYPE;
    }
}
