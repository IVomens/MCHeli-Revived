package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.List;

/** The selected weapon of every seat of an aircraft, pilot first. */
public record WeaponStatusMessage(int aircraftId, List<Byte> weaponIds) implements ClientboundMessage {

    public static final int MAX_SEATS = 256;

    private static final WireCodec<WeaponStatusMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, WeaponStatusMessage::aircraftId,
            WireCodec.list(WireCodec.BYTE, MAX_SEATS), WeaponStatusMessage::weaponIds,
            WeaponStatusMessage::new);

    public static final MessageType<WeaponStatusMessage> TYPE =
            MessageType.clientbound("aircraft/weapon_status", CODEC);

    public WeaponStatusMessage {
        weaponIds = List.copyOf(weaponIds);
    }

    @Override
    public MessageType<WeaponStatusMessage> messageType() {
        return TYPE;
    }
}
