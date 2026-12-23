package com.ivomens.mcheli.compat;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;

/**
 * The vanilla {@link Explosion} constructor, whose parameters differ between Minecraft versions: 1.21.1 also
 * takes the particles and the sound of vanilla's own effect, which 1.20.1 hard-codes. The mod draws and plays its
 * explosions itself, so they do not matter. This is the 1.20.1 half (docs/PORT_1_20_1.md §5.2); the explosion's
 * other version differences are in {@link ExplosionHooks}.
 * <p>
 * 1.20.1's {@code Explosion} keeps its radius and block interaction private, which 1.21.1 offers through
 * {@code radius()} and {@code getBlockInteraction()}; this class keeps them for {@link ExplosionHooks}.
 */
public abstract class VersionedExplosion extends Explosion {

    private final float blastRadius;
    private final Explosion.BlockInteraction interaction;

    /**
     * An explosion with no damage calculator of its own (vanilla's, from the source entity) and vanilla's
     * effect.
     */
    protected VersionedExplosion(Level level, @Nullable Entity source, @Nullable DamageSource damageSource,
                                 double x, double y, double z, float radius, boolean fire,
                                 Explosion.BlockInteraction interaction) {
        super(level, source, damageSource, null, x, y, z, radius, fire, interaction);
        this.blastRadius = radius;
        this.interaction = interaction;
    }

    /** The radius the explosion was made with, which 1.21.1 returns from {@code radius()}. */
    final float blastRadius() {
        return this.blastRadius;
    }

    /** What the explosion does to blocks, which 1.21.1 returns from {@code getBlockInteraction()}. */
    final Explosion.BlockInteraction interaction() {
        return this.interaction;
    }
}
