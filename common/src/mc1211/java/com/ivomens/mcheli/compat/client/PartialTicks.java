package com.ivomens.mcheli.compat.client;

import net.minecraft.client.Minecraft;

/**
 * The partial tick of the frame being drawn, for code that is not handed one. 1.21.1 keeps it in the
 * {@code DeltaTracker} of {@code Minecraft.getTimer()} (and hands that tracker to the frame and HUD hooks, whose
 * loader glue turns it into a float for the shared code); 1.20.1 has a float, {@code Minecraft.getFrameTime()}, and
 * no tick freezing. This is the 1.21.1 half.
 */
public final class PartialTicks {

    private PartialTicks() {
    }

    /** The frame's partial tick as entity renderers get it (1.0 while the game's ticks are frozen). */
    public static float frame() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }
}
