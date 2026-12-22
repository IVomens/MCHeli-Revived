package com.ivomens.mcheli.world.uavstation.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** Connects the sender to a UAV paired with the station, so they control it from there. */
public record UavConnectMessage(int stationId, UUID uavId) implements ServerboundMessage {

    private static final WireCodec<UavConnectMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, UavConnectMessage::stationId,
            WireCodec.UUID, UavConnectMessage::uavId,
            UavConnectMessage::new);

    public static final MessageType<UavConnectMessage> TYPE = MessageType.serverbound("uav/connect", CODEC);

    @Override
    public MessageType<UavConnectMessage> messageType() {
        return TYPE;
    }
}
