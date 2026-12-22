package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Releases every wingman following the aircraft the sender is riding. */
public record WingmanStopAllMessage() implements ServerboundMessage {

    private static final WireCodec<WingmanStopAllMessage> CODEC =
            WireCodec.unit(new WingmanStopAllMessage());

    public static final MessageType<WingmanStopAllMessage> TYPE = MessageType.serverbound("wingman/stop_all", CODEC);

    @Override
    public MessageType<WingmanStopAllMessage> messageType() {
        return TYPE;
    }
}
