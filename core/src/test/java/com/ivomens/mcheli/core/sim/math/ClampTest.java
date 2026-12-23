package com.ivomens.mcheli.core.sim.math;

import org.junit.jupiter.api.Test;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

/**
 * {@link Clamp} gives what Java 21's {@code Math.clamp} gives, bit for bit, and fails where it fails. The tests run
 * on Java 21, so they call {@code Math.clamp} itself (by reflection: this module compiles against Java 17).
 */
class ClampTest {

    private static final double[] DOUBLES = {
            Double.NEGATIVE_INFINITY, -Double.MAX_VALUE, -2.5, -1.0, -0.0, 0.0, Double.MIN_VALUE, 0.25, 1.0, 2.5,
            Double.MAX_VALUE, Double.POSITIVE_INFINITY, Double.NaN};
    private static final float[] FLOATS = {
            Float.NEGATIVE_INFINITY, -Float.MAX_VALUE, -2.5F, -1.0F, -0.0F, 0.0F, Float.MIN_VALUE, 0.25F, 1.0F, 2.5F,
            Float.MAX_VALUE, Float.POSITIVE_INFINITY, Float.NaN};
    private static final long[] LONGS = {Long.MIN_VALUE, Integer.MIN_VALUE - 1L, -3L, -1L, 0L, 1L, 3L,
            Integer.MAX_VALUE + 1L, Long.MAX_VALUE};
    private static final int[] INTS = {Integer.MIN_VALUE, -3, -1, 0, 1, 3, Integer.MAX_VALUE};

    @Test
    void doublesMatchJava21() throws ReflectiveOperationException {
        Method java21 = java21(double.class, double.class, double.class);
        for (double value : DOUBLES) {
            for (double min : DOUBLES) {
                for (double max : DOUBLES) {
                    Object expected = call(java21, value, min, max);
                    Object actual = call(() -> Clamp.clamp(value, min, max));
                    assertSame(expected, actual, value + " in [" + min + ", " + max + "]");
                }
            }
        }
    }

    @Test
    void floatsMatchJava21() throws ReflectiveOperationException {
        Method java21 = java21(float.class, float.class, float.class);
        for (float value : FLOATS) {
            for (float min : FLOATS) {
                for (float max : FLOATS) {
                    Object expected = call(java21, value, min, max);
                    Object actual = call(() -> Clamp.clamp(value, min, max));
                    assertSame(expected, actual, value + " in [" + min + ", " + max + "]");
                }
            }
        }
    }

    @Test
    void longsMatchJava21() throws ReflectiveOperationException {
        Method java21 = java21(long.class, long.class, long.class);
        for (long value : LONGS) {
            for (long min : LONGS) {
                for (long max : LONGS) {
                    Object expected = call(java21, value, min, max);
                    Object actual = call(() -> Clamp.clamp(value, min, max));
                    assertSame(expected, actual, value + " in [" + min + ", " + max + "]");
                }
            }
        }
    }

    @Test
    void longsToIntsMatchJava21() throws ReflectiveOperationException {
        Method java21 = java21(long.class, int.class, int.class);
        for (long value : LONGS) {
            for (int min : INTS) {
                for (int max : INTS) {
                    Object expected = call(java21, value, min, max);
                    Object actual = call(() -> Clamp.clamp(value, min, max));
                    assertSame(expected, actual, value + " in [" + min + ", " + max + "]");
                }
            }
        }
    }

    @Test
    void anInvertedRangeIsAnError() {
        assertThrows(IllegalArgumentException.class, () -> Clamp.clamp(0.5, 1.0, 0.0));
        assertThrows(IllegalArgumentException.class, () -> Clamp.clamp(0.5F, Float.NaN, 1.0F));
        assertThrows(IllegalArgumentException.class, () -> Clamp.clamp(5, 3, 1));
    }

    /** The result, or the class of the exception it threw. */
    /** Java 21's {@code Math.clamp}; the comparisons are skipped on an older Java (the 1.20.1 build runs on 17). */
    private static Method java21(Class<?>... parameters) {
        try {
            return Math.class.getMethod("clamp", parameters);
        } catch (NoSuchMethodException e) {
            assumeTrue(false, "Math.clamp is new in Java 21; this is Java " + Runtime.version().feature());
            throw new IllegalStateException(e);
        }
    }

    private static Object call(Method method, Object... arguments) throws IllegalAccessException {
        try {
            return method.invoke(null, arguments);
        } catch (InvocationTargetException e) {
            return e.getCause().getClass();
        }
    }

    private static Object call(java.util.function.Supplier<Object> clamp) {
        try {
            return clamp.get();
        } catch (RuntimeException e) {
            return e.getClass();
        }
    }

    /** Equal results, telling -0.0 from 0.0 and NaN from NaN as the boxed values' equals does. */
    private static void assertSame(Object expected, Object actual, String message) {
        assertEquals(Objects.requireNonNull(expected), actual, message);
        assertEquals(expected.getClass(), actual.getClass(), message);
    }
}
