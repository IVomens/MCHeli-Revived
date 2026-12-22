package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.combat.guidance.ThreatSeeker;
import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * What a radar warning receiver threat is: the kind of emitter and what it is doing (the
 * {@code RWRThreatEvent} constants), and for a missile what it seeks with ({@link ThreatSeeker#NONE}
 * for a radar).
 */
public record RwrThreatKind(byte emitterKind, byte threatMode, ThreatSeeker seeker) {

    public static final WireCodec<RwrThreatKind> CODEC = WireCodec.composite(
            WireCodec.BYTE, RwrThreatKind::emitterKind,
            WireCodec.BYTE, RwrThreatKind::threatMode,
            WireCodec.enumOf(ThreatSeeker.class), RwrThreatKind::seeker,
            RwrThreatKind::new);
}
