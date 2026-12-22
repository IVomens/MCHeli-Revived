package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * The global formation settings: where followers fly relative to the leader, how many may follow,
 * and the altitude band they attack in.
 */
public record FormationSettings(double sideDist, double altOffset, double rearDist, int maxWingmen,
                                double minAttackAltitude, double maxAttackAltitude) {

    public static final WireCodec<FormationSettings> CODEC = WireCodec.composite(
            WireCodec.DOUBLE, FormationSettings::sideDist,
            WireCodec.DOUBLE, FormationSettings::altOffset,
            WireCodec.DOUBLE, FormationSettings::rearDist,
            WireCodec.INT, FormationSettings::maxWingmen,
            WireCodec.DOUBLE, FormationSettings::minAttackAltitude,
            WireCodec.DOUBLE, FormationSettings::maxAttackAltitude,
            FormationSettings::new);

    /** False when any distance is NaN or infinite; such settings are ignored. */
    public boolean isFinite() {
        return Double.isFinite(sideDist) && Double.isFinite(altOffset) && Double.isFinite(rearDist)
                && Double.isFinite(minAttackAltitude) && Double.isFinite(maxAttackAltitude);
    }
}
