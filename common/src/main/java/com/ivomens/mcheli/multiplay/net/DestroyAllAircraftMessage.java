package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Scoreboard screen: destroys every aircraft on the server. */
public record DestroyAllAircraftMessage() implements ServerboundMessage {

    private static final WireCodec<DestroyAllAircraftMessage> CODEC =
            WireCodec.unit(new DestroyAllAircraftMessage());

    public static final MessageType<DestroyAllAircraftMessage> TYPE =
            MessageType.serverbound("multiplay/destroy_all_aircraft", CODEC);

    @Override
    public MessageType<DestroyAllAircraftMessage> messageType() {
        return TYPE;
    }
}
