package com.ivomens.mcheli.networking;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** The extra spawn data of a {@link SpawnDataEntity} the player just started tracking. */
public record EntitySpawnDataMessage(int entityId, byte[] data) implements ClientboundMessage {

    public static final int MAX_DATA_LENGTH = 32767;

    private static final WireCodec<EntitySpawnDataMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, EntitySpawnDataMessage::entityId,
            WireCodec.bytes(MAX_DATA_LENGTH), EntitySpawnDataMessage::data,
            EntitySpawnDataMessage::new);

    public static final MessageType<EntitySpawnDataMessage> TYPE =
            MessageType.clientbound("networking/entity_spawn_data", CODEC);

    @Override
    public MessageType<EntitySpawnDataMessage> messageType() {
        return TYPE;
    }
}
