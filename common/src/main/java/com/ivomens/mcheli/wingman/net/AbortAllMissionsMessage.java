package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Aborts every autonomous mission the sender may order; for operators that is every mission. */
public record AbortAllMissionsMessage() implements ServerboundMessage {

    private static final WireCodec<AbortAllMissionsMessage> CODEC =
            WireCodec.unit(new AbortAllMissionsMessage());

    public static final MessageType<AbortAllMissionsMessage> TYPE =
            MessageType.serverbound("wingman/abort_all_missions", CODEC);

    @Override
    public MessageType<AbortAllMissionsMessage> messageType() {
        return TYPE;
    }
}
