package com.ivomens.mcheli.util;

/**
 * Colours packed as {@code 0xAABBGGRR}, the order vertex buffers store them in: vanilla's
 * {@code FastColor.ABGR32.fromArgb32}, which 1.20.1 does not have, written out so it is the same on every
 * Minecraft version ({@code ArgbTest} checks it against vanilla's).
 */
public final class Abgr {

    private static final int ALPHA_AND_GREEN = 0xFF00FF00;
    private static final int RED = 0xFF0000;
    private static final int BLUE = 0xFF;

    private Abgr() {
    }

    /** {@code argb} with its red and blue channels swapped. */
    public static int fromArgb(int argb) {
        return argb & ALPHA_AND_GREEN | (argb & RED) >> 16 | (argb & BLUE) << 16;
    }
}
