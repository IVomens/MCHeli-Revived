package com.ivomens.mcheli.inspector.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** {@code /mcheli inspect} found a vehicle: the operator's client opens the inspector on it. */
public record OpenInspectorMessage(int entityId) implements ClientboundMessage {

    private static final WireCodec<OpenInspectorMessage> CODEC =
            WireCodec.VAR_INT.mapInt(OpenInspectorMessage::new, OpenInspectorMessage::entityId);

    public static final MessageType<OpenInspectorMessage> TYPE = MessageType.clientbound("inspector/open", CODEC);

    @Override
    public MessageType<OpenInspectorMessage> messageType() {
        return TYPE;
    }
}
