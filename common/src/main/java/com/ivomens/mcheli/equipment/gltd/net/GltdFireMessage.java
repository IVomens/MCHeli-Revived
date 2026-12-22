package com.ivomens.mcheli.equipment.gltd.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Fires the laser of the designator the sender operates. */
public record GltdFireMessage() implements ServerboundMessage {

    private static final WireCodec<GltdFireMessage> CODEC = WireCodec.unit(new GltdFireMessage());

    public static final MessageType<GltdFireMessage> TYPE = MessageType.serverbound("gltd/fire", CODEC);

    @Override
    public MessageType<GltdFireMessage> messageType() {
        return TYPE;
    }
}
