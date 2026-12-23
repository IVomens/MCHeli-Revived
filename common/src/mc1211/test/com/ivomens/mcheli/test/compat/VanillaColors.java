package com.ivomens.mcheli.test.compat;

import net.minecraft.util.FastColor;

/**
 * Vanilla's colour maths, the references of {@code ArgbTest}.
 *
 * <p>Minecraft 1.21.1: the {@code FastColor} methods {@code Argb} and {@code Abgr} stand in for,
 * {@code ARGB32.color(alpha, rgb)}, {@code ARGB32.opaque}, {@code ARGB32.colorFromFloat} and
 * {@code ABGR32.fromArgb32}.
 */
public final class VanillaColors {

    private VanillaColors() {
    }

    public static int color(int alpha, int rgb) {
        return FastColor.ARGB32.color(alpha, rgb);
    }

    public static int opaque(int argb) {
        return FastColor.ARGB32.opaque(argb);
    }

    public static int abgrFromArgb(int argb) {
        return FastColor.ABGR32.fromArgb32(argb);
    }

    public static int fromFloats(float alpha, float red, float green, float blue) {
        return FastColor.ARGB32.colorFromFloat(alpha, red, green, blue);
    }
}
