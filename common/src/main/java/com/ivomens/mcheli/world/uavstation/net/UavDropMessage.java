package com.ivomens.mcheli.world.uavstation.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** Drops a UAV from the station's paired list, so other stations can pair with it. */
public record UavDropMessage(int stationId, UUID uavId) implements ServerboundMessage {

    private static final WireCodec<UavDropMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, UavDropMessage::stationId,
            WireCodec.UUID, UavDropMessage::uavId,
            UavDropMessage::new);

    public static final MessageType<UavDropMessage> TYPE = MessageType.serverbound("uav/drop", CODEC);

    @Override
    public MessageType<UavDropMessage> messageType() {
        return TYPE;
    }
}
