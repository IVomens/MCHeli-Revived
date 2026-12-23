package com.ivomens.mcheli.compat.client;

import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.particles.ParticleTypes;

import javax.annotation.Nullable;

/**
 * The coloured potion swirls of legacy effect scripts ({@code mobspell}, {@code mobspellambient}).
 *
 * <p>Minecraft 1.20.1: the swirls are plain particle types that take their colour from the motion arguments, as
 * in 1.12, and the ambient kind is a type of its own drawn at alpha 0.15. The particle's vertical speed starts
 * from the green channel (vanilla's spell particle keeps the motion's y), where 1.21.1 starts it from zero.
 */
public final class SpellParticles {

    private SpellParticles() {
    }

    /** A swirl of the colour (0 to 1 per channel), or null when the engine made none. */
    @Nullable
    public static Particle create(ParticleEngine engine, boolean ambient, double x, double y, double z,
                                  float red, float green, float blue) {
        return engine.createParticle(ambient ? ParticleTypes.AMBIENT_ENTITY_EFFECT : ParticleTypes.ENTITY_EFFECT,
                x, y, z, red, green, blue);
    }
}
