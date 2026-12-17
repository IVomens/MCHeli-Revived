package com.ivomens.mcheli.core.sim.math;

/**
 * Java 21's {@code Math.clamp}, for the code that also builds for Minecraft 1.20.1 on Java 17. The overloads,
 * results and errors are the same: a minimum above the maximum, or a NaN bound, throws
 * {@link IllegalArgumentException}, a NaN value stays NaN, and -0.0 clamped to [0, 1] gives 0.0. That last part is
 * where it differs from {@link LegacyMath#clamp(double, double, double)}, which keeps the game's own behaviour.
 */
public final class Clamp {

    private Clamp() {
    }

    /** {@code value} limited to [min, max], as an int; called with ints as well. */
    public static int clamp(long value, int min, int max) {
        if (min > max) {
            throw new IllegalArgumentException(min + " > " + max);
        }
        return (int) Math.min(max, Math.max(value, min));
    }

    /** {@code value} limited to [min, max]. */
    public static long clamp(long value, long min, long max) {
        if (min > max) {
            throw new IllegalArgumentException(min + " > " + max);
        }
        return Math.min(max, Math.max(value, min));
    }

    /** {@code value} limited to [min, max]. */
    public static double clamp(double value, double min, double max) {
        // one branch on the common path: min < max and neither is NaN
        if (!(min < max)) {
            if (Double.isNaN(min)) {
                throw new IllegalArgumentException("min is NaN");
            }
            if (Double.isNaN(max)) {
                throw new IllegalArgumentException("max is NaN");
            }
            if (Double.compare(min, max) > 0) {
                throw new IllegalArgumentException(min + " > " + max);
            }
        }
        return Math.min(max, Math.max(value, min));
    }

    /** {@code value} limited to [min, max]. */
    public static float clamp(float value, float min, float max) {
        if (!(min < max)) {
            if (Float.isNaN(min)) {
                throw new IllegalArgumentException("min is NaN");
            }
            if (Float.isNaN(max)) {
                throw new IllegalArgumentException("max is NaN");
            }
            if (Float.compare(min, max) > 0) {
                throw new IllegalArgumentException(min + " > " + max);
            }
        }
        return Math.min(max, Math.max(value, min));
    }
}
