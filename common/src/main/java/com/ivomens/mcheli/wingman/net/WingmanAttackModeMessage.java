package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** Lets a wingman attack on its own, or makes it hold fire. */
public record WingmanAttackModeMessage(UUID wingmanId, boolean autoAttack) implements ServerboundMessage {

    private static final WireCodec<WingmanAttackModeMessage> CODEC = WireCodec.composite(
            WireCodec.UUID, WingmanAttackModeMessage::wingmanId,
            WireCodec.BOOL, WingmanAttackModeMessage::autoAttack,
            WingmanAttackModeMessage::new);

    public static final MessageType<WingmanAttackModeMessage> TYPE =
            MessageType.serverbound("wingman/attack_mode", CODEC);

    @Override
    public MessageType<WingmanAttackModeMessage> messageType() {
        return TYPE;
    }
}
