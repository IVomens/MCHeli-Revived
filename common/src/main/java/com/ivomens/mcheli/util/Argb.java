package com.ivomens.mcheli.util;

import net.minecraft.util.Mth;

/**
 * Colours packed as {@code 0xAARRGGBB}, the int maths of vanilla's {@code FastColor.ARGB32} written out here so
 * it is the same on every Minecraft version (1.20.1 lacks several of these methods). The results are bit for bit
 * those of vanilla's methods of the same names, which {@code ArgbTest} checks.
 */
public final class Argb {

    private static final int RGB = 0xFFFFFF;
    private static final int ALPHA = 0xFF000000;
    private static final float CHANNEL_MAX = 255.0F;

    private Argb() {
    }

    /** The colour of {@code rgb} with alpha {@code alpha} (0–255); the alpha bits of {@code rgb} are dropped. */
    public static int color(int alpha, int rgb) {
        return alpha << 24 | rgb & RGB;
    }

    /** {@code argb} with full alpha. */
    public static int opaque(int argb) {
        return argb | ALPHA;
    }

    /** The colour of four channels in 0–1, each scaled to 0–255 and rounded down. */
    public static int fromFloats(float alpha, float red, float green, float blue) {
        return channel(alpha) << 24 | channel(red) << 16 | channel(green) << 8 | channel(blue);
    }

    private static int channel(float value) {
        return Mth.floor(value * CHANNEL_MAX);
    }
}
