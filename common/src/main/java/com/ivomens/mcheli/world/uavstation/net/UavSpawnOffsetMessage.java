package com.ivomens.mcheli.world.uavstation.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Where, relative to the station the sender is in, the station places UAVs it launches. */
public record UavSpawnOffsetMessage(byte x, byte y, byte z) implements ServerboundMessage {

    private static final WireCodec<UavSpawnOffsetMessage> CODEC = WireCodec.composite(
            WireCodec.BYTE, UavSpawnOffsetMessage::x,
            WireCodec.BYTE, UavSpawnOffsetMessage::y,
            WireCodec.BYTE, UavSpawnOffsetMessage::z,
            UavSpawnOffsetMessage::new);

    public static final MessageType<UavSpawnOffsetMessage> TYPE = MessageType.serverbound("uav/spawn_offset", CODEC);

    @Override
    public MessageType<UavSpawnOffsetMessage> messageType() {
        return TYPE;
    }
}
