package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * One radar warning receiver threat: the emitter, what kind it is, what it is doing and, for a missile,
 * what it seeks with ({@link RwrThreatKind}), and where it comes from.
 */
public record RwrThreat(int emitterId, RwrThreatKind kind, String sourceName, float angleDeg, RwrSignal signal) {

    static final int MAX_NAME_LENGTH = 256;

    public static final WireCodec<RwrThreat> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, RwrThreat::emitterId,
            RwrThreatKind.CODEC, RwrThreat::kind,
            WireCodec.utf(MAX_NAME_LENGTH), RwrThreat::sourceName,
            WireCodec.FLOAT, RwrThreat::angleDeg,
            RwrSignal.CODEC, RwrThreat::signal,
            RwrThreat::new);

    /** Cuts a name to the length the codec accepts; null becomes empty. */
    public static String shortName(String name) {
        if (name == null) {
            return "";
        }
        return name.length() <= MAX_NAME_LENGTH ? name : name.substring(0, MAX_NAME_LENGTH);
    }
}
