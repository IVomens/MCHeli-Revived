package com.ivomens.mcheli.compat;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * The vanilla {@link Explosion} constructor, whose parameters differ between Minecraft versions: 1.21.1 also
 * takes the particles and the sound of vanilla's own effect, which 1.20.1 hard-codes. The mod draws and plays its
 * explosions itself, so they are vanilla's defaults and unused. This is the 1.21.1 half (docs/PORT_1_20_1.md §5.2);
 * the explosion's other version differences are in {@link ExplosionHooks}.
 */
public abstract class VersionedExplosion extends Explosion {

    /**
     * An explosion with no damage calculator of its own (vanilla's, from the source entity) and vanilla's
     * effect.
     */
    protected VersionedExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource,
                                 double x, double y, double z, float radius, boolean fire,
                                 Explosion.BlockInteraction interaction) {
        super(level, source, damageSource, null, x, y, z, radius, fire, interaction,
                ParticleTypes.EXPLOSION, ParticleTypes.EXPLOSION_EMITTER, SoundEvents.GENERIC_EXPLODE);
    }
}
