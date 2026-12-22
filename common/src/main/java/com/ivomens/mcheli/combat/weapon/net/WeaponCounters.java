package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** Ammunition and cooldowns of a weapon, in rounds and ticks. */
public record WeaponCounters(short ammo, short reserveAmmo, short cooldown, short reloadCooldown) {

    public static final WireCodec<WeaponCounters> CODEC = WireCodec.composite(
            WireCodec.SHORT, WeaponCounters::ammo,
            WireCodec.SHORT, WeaponCounters::reserveAmmo,
            WireCodec.SHORT, WeaponCounters::cooldown,
            WireCodec.SHORT, WeaponCounters::reloadCooldown,
            WeaponCounters::new);
}
