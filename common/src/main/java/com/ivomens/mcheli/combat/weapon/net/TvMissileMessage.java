package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** The TV-guided missile an aircraft just fired, so its gunner can steer it. */
public record TvMissileMessage(int aircraftId, int missileId) implements ClientboundMessage {

    private static final WireCodec<TvMissileMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, TvMissileMessage::aircraftId,
            WireCodec.VAR_INT, TvMissileMessage::missileId,
            TvMissileMessage::new);

    public static final MessageType<TvMissileMessage> TYPE = MessageType.clientbound("combat/tv_missile", CODEC);

    @Override
    public MessageType<TvMissileMessage> messageType() {
        return TYPE;
    }
}
