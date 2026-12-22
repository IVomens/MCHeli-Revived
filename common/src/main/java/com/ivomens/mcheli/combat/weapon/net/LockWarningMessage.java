package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Something locked onto the player or the aircraft they crew. */
public record LockWarningMessage() implements ClientboundMessage {

    private static final WireCodec<LockWarningMessage> CODEC = WireCodec.unit(new LockWarningMessage());

    public static final MessageType<LockWarningMessage> TYPE = MessageType.clientbound("combat/lock_warning", CODEC);

    @Override
    public MessageType<LockWarningMessage> messageType() {
        return TYPE;
    }
}
