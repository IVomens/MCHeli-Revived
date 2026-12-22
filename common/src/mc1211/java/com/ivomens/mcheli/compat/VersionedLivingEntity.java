package com.ivomens.mcheli.compat;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * {@link VersionedEntity} for the mod's living entities: the {@link LivingEntity} methods whose signatures differ
 * between Minecraft versions, handed to methods of the mod's own. This is the 1.21.1 half.
 *
 * <ul>
 *   <li>Synched data, as in {@link VersionedEntity}: subclasses override {@link #defineData()}, after
 *   {@code LivingEntity}'s own definitions.</li>
 *   <li>Size: 1.21.1 asks {@code getDefaultDimensions(Pose)} and scales it, 1.20.1 asks
 *   {@code getDimensions(Pose)}. Subclasses override {@link #defaultDimensions}.</li>
 *   <li>Dimension travel: 1.21.1's {@code canChangeDimensions} takes the two levels, 1.20.1's none.
 *   Subclasses override {@link #staysInDimension()}.</li>
 * </ul>
 */
public abstract class VersionedLivingEntity extends LivingEntity {

    /** The definitions being collected, only while the {@code Entity} constructor defines the synched data. */
    private SynchedEntityData.Builder definitions;

    protected VersionedLivingEntity(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected final void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        super.defineSynchedData(builder);
        this.definitions = builder;
        this.defineData();
        this.definitions = null;
    }

    /**
     * Defines this entity's synched data with {@link #define}, after {@code LivingEntity}'s. Called once, from the
     * {@code Entity} constructor, before the subclass's fields are initialised.
     */
    protected void defineData() {
    }

    /** Defines one synched value with its initial value; only from {@link #defineData()}. */
    protected final <T> void define(EntityDataAccessor<T> accessor, T value) {
        this.definitions.define(accessor, value);
    }

    @Override
    protected final @NotNull EntityDimensions getDefaultDimensions(@NotNull Pose pose) {
        return this.defaultDimensions(pose);
    }

    /** The size in a pose, before {@code LivingEntity} scales it. */
    protected @NotNull EntityDimensions defaultDimensions(@NotNull Pose pose) {
        return super.getDefaultDimensions(pose);
    }

    @Override
    public final boolean canChangeDimensions(@NotNull Level oldLevel, @NotNull Level newLevel) {
        return !this.staysInDimension() && super.canChangeDimensions(oldLevel, newLevel);
    }

    /** True when portals never take this entity to another dimension. */
    protected boolean staysInDimension() {
        return false;
    }
}
