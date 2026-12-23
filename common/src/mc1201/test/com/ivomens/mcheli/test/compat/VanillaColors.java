package com.ivomens.mcheli.test.compat;

import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Vanilla's colour maths, the references of {@code ArgbTest}.
 *
 * <p>Minecraft 1.20.1's {@code FastColor} has fewer methods; each reference is its nearest vanilla counterpart:
 * {@code ABGR32.color(alpha, packed)} and {@code ABGR32.opaque} replace the colour's alpha bits whatever the channel
 * order, so they are 1.21.1's {@code ARGB32.color(alpha, rgb)} and {@code ARGB32.opaque}; the ARGB to ABGR swap is
 * {@code ABGR32.color} over {@code ARGB32}'s channel readers; and the colour from floats is {@code ARGB32.color}
 * over channels scaled by 255 and rounded down with {@code Mth.floor}, which is how 1.21.1's
 * {@code colorFromFloat} is defined (1.20.1 has neither it nor its {@code as8BitChannel}).
 */
public final class VanillaColors {

    private static final float CHANNEL_MAX = 255.0F;

    private VanillaColors() {
    }

    public static int color(int alpha, int rgb) {
        return FastColor.ABGR32.color(alpha, rgb);
    }

    public static int opaque(int argb) {
        return FastColor.ABGR32.opaque(argb);
    }

    public static int abgrFromArgb(int argb) {
        return FastColor.ABGR32.color(FastColor.ARGB32.alpha(argb), FastColor.ARGB32.blue(argb),
                FastColor.ARGB32.green(argb), FastColor.ARGB32.red(argb));
    }

    public static int fromFloats(float alpha, float red, float green, float blue) {
        return FastColor.ARGB32.color(Mth.floor(alpha * CHANNEL_MAX), Mth.floor(red * CHANNEL_MAX),
                Mth.floor(green * CHANNEL_MAX), Mth.floor(blue * CHANNEL_MAX));
    }
}
