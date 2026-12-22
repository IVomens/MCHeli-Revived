package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Retargets a guided missile the sender fired; a target id of 0 clears the target. */
public record MissileTargetMessage(int targetId, int missileId) implements ServerboundMessage {

    private static final WireCodec<MissileTargetMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, MissileTargetMessage::targetId,
            WireCodec.VAR_INT, MissileTargetMessage::missileId,
            MissileTargetMessage::new);

    public static final MessageType<MissileTargetMessage> TYPE =
            MessageType.serverbound("combat/missile_target", CODEC);

    @Override
    public MessageType<MissileTargetMessage> messageType() {
        return TYPE;
    }
}
