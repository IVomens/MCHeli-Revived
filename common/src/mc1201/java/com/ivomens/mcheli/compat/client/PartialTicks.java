package com.ivomens.mcheli.compat.client;

import net.minecraft.client.Minecraft;

/**
 * The partial tick of the frame being drawn, for code that is not handed one. 1.21.1 keeps it in the
 * {@code DeltaTracker} of {@code Minecraft.getTimer()}; 1.20.1 has a float, {@code Minecraft.getFrameTime()}, which
 * holds the paused partial tick while the game is paused, as 1.21.1's does. 1.20.1 has no tick freezing, so it is
 * never the 1.0 that 1.21.1 gives while ticks are frozen. This is the 1.20.1 half.
 */
public final class PartialTicks {

    private PartialTicks() {
    }

    /** The frame's partial tick as entity renderers get it (1.0 while the game's ticks are frozen). */
    public static float frame() {
        return Minecraft.getInstance().getFrameTime();
    }
}
