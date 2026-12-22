package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * How a laser beam looks: colour, width, lifetime in ticks, whether it pulses, and how far from the
 * muzzle it starts being drawn.
 */
public record LaserBeamStyle(int argb, float width, int life, boolean pulsate, double renderStartDist) {

    public static final WireCodec<LaserBeamStyle> CODEC = WireCodec.composite(
            WireCodec.INT, LaserBeamStyle::argb,
            WireCodec.FLOAT, LaserBeamStyle::width,
            WireCodec.VAR_INT, LaserBeamStyle::life,
            WireCodec.BOOL, LaserBeamStyle::pulsate,
            WireCodec.DOUBLE, LaserBeamStyle::renderStartDist,
            LaserBeamStyle::new);
}
