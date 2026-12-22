package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** Loaded and reserve ammunition of one weapon. */
public record AmmoCount(short ammo, short reserveAmmo) {

    public static final WireCodec<AmmoCount> CODEC = WireCodec.composite(
            WireCodec.SHORT, AmmoCount::ammo,
            WireCodec.SHORT, AmmoCount::reserveAmmo,
            AmmoCount::new);
}
