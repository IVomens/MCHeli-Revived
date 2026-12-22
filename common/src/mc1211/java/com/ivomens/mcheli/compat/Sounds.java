package com.ivomens.mcheli.compat;

import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * Vanilla sound events the versions declare differently.
 *
 * <p>Minecraft 1.21.1: {@code SoundEvents.GENERIC_EXPLODE} is a registry holder.
 */
public final class Sounds {

    private Sounds() {
    }

    /** The explosion sound. */
    public static Holder<SoundEvent> genericExplode() {
        return SoundEvents.GENERIC_EXPLODE;
    }
}
