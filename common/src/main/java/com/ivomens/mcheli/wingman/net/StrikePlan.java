package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** Where an order sends the wingman and how it attacks there. */
public record StrikePlan(double targetX, double targetZ, double orbitRadius, boolean orbitAttack, int strikePasses) {

    public static final WireCodec<StrikePlan> CODEC = WireCodec.composite(
            WireCodec.DOUBLE, StrikePlan::targetX,
            WireCodec.DOUBLE, StrikePlan::targetZ,
            WireCodec.DOUBLE, StrikePlan::orbitRadius,
            WireCodec.BOOL, StrikePlan::orbitAttack,
            WireCodec.INT, StrikePlan::strikePasses,
            StrikePlan::new);
}
