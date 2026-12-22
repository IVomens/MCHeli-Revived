package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** The pilot's aim of a turret that turns independently of the aircraft, when {@code active}. */
public record DetachedAim(boolean active, float yaw, float pitch) {

    public static final WireCodec<DetachedAim> CODEC = WireCodec.composite(
            WireCodec.BOOL, DetachedAim::active,
            WireCodec.FLOAT, DetachedAim::yaw,
            WireCodec.FLOAT, DetachedAim::pitch,
            DetachedAim::new);

    /** This aim with an angle that is not finite replaced by 0. */
    public DetachedAim sanitized() {
        return new DetachedAim(active, WeaponUse.finiteOrZero(yaw), WeaponUse.finiteOrZero(pitch));
    }
}
