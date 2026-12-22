package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** How strong a radar warning receiver threat is and how sure the receiver is of it, both 0 to 1. */
public record RwrSignal(float strength, float confidence) {

    public static final WireCodec<RwrSignal> CODEC = WireCodec.composite(
            WireCodec.FLOAT, RwrSignal::strength,
            WireCodec.FLOAT, RwrSignal::confidence,
            RwrSignal::new);
}
