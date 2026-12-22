package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** The weapon to switch to (-1 for none) and the flare type to fire (0 for none). */
public record WeaponSelection(byte switchWeapon, byte flareType) {

    public static final WireCodec<WeaponSelection> CODEC = WireCodec.composite(
            WireCodec.BYTE, WeaponSelection::switchWeapon,
            WireCodec.BYTE, WeaponSelection::flareType,
            WeaponSelection::new);
}
