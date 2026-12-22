package com.ivomens.mcheli.compat;

/**
 * The Minecraft version this jar is built for: Minecraft 1.21.1. Every version's overlay
 * (common/src/mc&lt;version&gt;/java) has this class with the same constant and its own value
 * (docs/PORT_1_20_1.md §5.2).
 *
 * <p>The value is a compile-time constant, so javac copies it into the classes that use it.
 */
public final class MinecraftVersion {

    /** The Minecraft version, as the game names it. */
    public static final String ID = "1.21.1";

    private MinecraftVersion() {
    }
}
