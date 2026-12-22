package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Asks for the selected weapon of every seat of an aircraft; answered with a {@link WeaponStatusMessage}. */
public record WeaponStatusRequestMessage(int aircraftId) implements ServerboundMessage {

    private static final WireCodec<WeaponStatusRequestMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, WeaponStatusRequestMessage::aircraftId,
            WeaponStatusRequestMessage::new);

    public static final MessageType<WeaponStatusRequestMessage> TYPE =
            MessageType.serverbound("aircraft/weapon_status_request", CODEC);

    @Override
    public MessageType<WeaponStatusRequestMessage> messageType() {
        return TYPE;
    }
}
