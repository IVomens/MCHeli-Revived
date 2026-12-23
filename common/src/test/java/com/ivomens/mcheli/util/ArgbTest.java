package com.ivomens.mcheli.util;

import com.ivomens.mcheli.test.compat.VanillaColors;
import org.junit.jupiter.api.Test;

import java.util.Random;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@link Argb} and {@link Abgr} against the vanilla methods they replace, over edge values and random ones (the running
 * version's, {@link VanillaColors}).
 */
class ArgbTest {

    private static final int SAMPLES = 100_000;
    private static final int[] EDGES = {0, 1, -1, 0xFF, 0x80, 0x100, 0xFFFFFF, 0x1000000, 0x7FFFFFFF, 0x80000000,
            0xFF000000, 0x00FF00FF, 0xFF00FF00, 0x12345678, 0x87654321, 300, -300};
    private static final float[] FLOAT_EDGES = {0F, 1F, 0.5F, 0.15F, 0.999F, 1.0001F, -0.001F, -1F, 2F, 1e-9F,
            Float.MIN_VALUE, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY};

    @Test
    void colorMatchesVanilla() {
        for (int a : EDGES) {
            for (int rgb : EDGES) {
                assertEquals(VanillaColors.color(a, rgb), Argb.color(a, rgb), () -> a + " " + rgb);
            }
        }
        Random random = new Random(1);
        for (int i = 0; i < SAMPLES; i++) {
            int a = i % 2 == 0 ? random.nextInt(256) : random.nextInt();
            int rgb = random.nextInt();
            assertEquals(VanillaColors.color(a, rgb), Argb.color(a, rgb));
        }
    }

    @Test
    void opaqueAndAbgrMatchVanilla() {
        Random random = new Random(2);
        for (int i = 0; i < SAMPLES + EDGES.length; i++) {
            int argb = i < EDGES.length ? EDGES[i] : random.nextInt();
            assertEquals(VanillaColors.opaque(argb), Argb.opaque(argb));
            assertEquals(VanillaColors.abgrFromArgb(argb), Abgr.fromArgb(argb));
        }
    }

    @Test
    void fromFloatsMatchesVanilla() {
        for (float a : FLOAT_EDGES) {
            for (float c : FLOAT_EDGES) {
                assertEquals(VanillaColors.fromFloats(a, c, 1 - c, c / 2), Argb.fromFloats(a, c, 1 - c, c / 2));
            }
        }
        Random random = new Random(3);
        for (int i = 0; i < SAMPLES; i++) {
            float a = random.nextFloat();
            float r = random.nextFloat() * 2 - 0.5F;
            float g = random.nextFloat();
            float b = random.nextFloat();
            assertEquals(VanillaColors.fromFloats(a, r, g, b), Argb.fromFloats(a, r, g, b));
        }
    }
}
