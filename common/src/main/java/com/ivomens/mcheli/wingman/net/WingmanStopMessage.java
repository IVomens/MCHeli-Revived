package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** Releases one wingman. */
public record WingmanStopMessage(UUID wingmanId) implements ServerboundMessage {

    private static final WireCodec<WingmanStopMessage> CODEC = WireCodec.composite(
            WireCodec.UUID, WingmanStopMessage::wingmanId,
            WingmanStopMessage::new);

    public static final MessageType<WingmanStopMessage> TYPE = MessageType.serverbound("wingman/stop", CODEC);

    @Override
    public MessageType<WingmanStopMessage> messageType() {
        return TYPE;
    }
}
