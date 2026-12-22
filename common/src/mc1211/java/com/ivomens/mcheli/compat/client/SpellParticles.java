package com.ivomens.mcheli.compat.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.FastColor;

import javax.annotation.Nullable;

/**
 * The coloured potion swirls of legacy effect scripts ({@code mobspell}, {@code mobspellambient}).
 *
 * <p>Minecraft 1.21.1: the colour is part of the particle options ({@link ColorParticleOption}), the ambient
 * kind is the same particle at alpha 0.15, and the particle gets no motion of its own.
 */
public final class SpellParticles {

    /** The alpha of the ambient (beacon) swirls. */
    private static final float AMBIENT_ALPHA = 0.15F;

    private SpellParticles() {
    }

    /** A swirl of the colour (0 to 1 per channel), or null when the engine made none. */
    @Nullable
    public static Particle create(ParticleEngine engine, boolean ambient, double x, double y, double z,
                                  float red, float green, float blue) {
        ColorParticleOption options = ambient
                ? ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, FastColor.ARGB32.colorFromFloat(AMBIENT_ALPHA, red, green, blue))
                : ColorParticleOption.create(ParticleTypes.ENTITY_EFFECT, red, green, blue);
        return engine.createParticle(options, x, y, z, 0.0, 0.0, 0.0);
    }
}
