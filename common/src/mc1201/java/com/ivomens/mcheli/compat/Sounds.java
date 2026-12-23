package com.ivomens.mcheli.compat;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;

/**
 * Vanilla sound events the versions declare differently.
 *
 * <p>Minecraft 1.20.1: {@code SoundEvents.GENERIC_EXPLODE} is the sound event itself; its registry holder is
 * the same reference holder 1.21.1 declares.
 */
public final class Sounds {

    private Sounds() {
    }

    /** The explosion sound. */
    public static Holder<SoundEvent> genericExplode() {
        return BuiltInRegistries.SOUND_EVENT.wrapAsHolder(SoundEvents.GENERIC_EXPLODE);
    }
}
