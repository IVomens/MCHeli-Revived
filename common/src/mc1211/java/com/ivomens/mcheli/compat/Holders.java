package com.ivomens.mcheli.compat;

import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;

import java.util.Optional;

/**
 * Registry holders where the versions differ in what is a holder or how one is looked up.
 *
 * <p>Minecraft 1.21.1: registries look a holder up by id, and a mob effect instance is made from the effect's
 * holder.
 */
public final class Holders {

    private Holders() {
    }

    /** The holder of a registered entry, by id. */
    public static <T> Optional<Holder.Reference<T>> lookup(Registry<T> registry, ResourceLocation id) {
        return registry.getHolder(id);
    }

    /** {@code new MobEffectInstance(effect, duration, amplifier, ambient, visible)}. */
    public static MobEffectInstance effectInstance(Holder<MobEffect> effect, int duration, int amplifier,
                                                   boolean ambient, boolean visible) {
        return new MobEffectInstance(effect, duration, amplifier, ambient, visible);
    }
}
