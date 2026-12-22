package com.ivomens.mcheli.compat;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.level.Level;

/**
 * {@link VersionedEntity} for the mod's thrown projectiles: the {@link ThrowableProjectile} methods whose
 * signatures differ between Minecraft versions, handed to methods of the mod's own. This is the 1.20.1 half.
 *
 * <ul>
 *   <li>Synched data, as in {@link VersionedEntity}: subclasses override {@link #defineData()}.</li>
 *   <li>Gravity: 1.21.1 asks {@code getDefaultGravity()} for a {@code double}, 1.20.1 {@code getGravity()} for a
 *   {@code float}. Subclasses override {@link #defaultGravity()}.</li>
 * </ul>
 */
public abstract class VersionedThrowableProjectile extends ThrowableProjectile {

    protected VersionedThrowableProjectile(EntityType<? extends ThrowableProjectile> type, Level level) {
        super(type, level);
    }

    protected VersionedThrowableProjectile(EntityType<? extends ThrowableProjectile> type, double x, double y,
                                           double z, Level level) {
        super(type, x, y, z, level);
    }

    protected VersionedThrowableProjectile(EntityType<? extends ThrowableProjectile> type, LivingEntity thrower,
                                           Level level) {
        super(type, thrower, level);
    }

    @Override
    protected final void defineSynchedData() {
        this.defineData();
    }

    /**
     * Defines this entity's synched data with {@link #define}. Called once, from the {@code Entity} constructor,
     * before the subclass's fields are initialised.
     */
    protected void defineData() {
    }

    /** Defines one synched value with its initial value; only from {@link #defineData()}. */
    protected final <T> void define(EntityDataAccessor<T> accessor, T value) {
        this.entityData.define(accessor, value);
    }

    @Override
    protected final float getGravity() {
        return (float) this.defaultGravity();
    }

    /**
     * The speed lost to gravity every tick, in blocks per tick. 1.20.1 applies it as a {@code float}, 1.21.1 as a
     * {@code double}, so only values a float holds exactly (such as 0) give the same motion on both.
     */
    protected double defaultGravity() {
        return super.getGravity();
    }
}
