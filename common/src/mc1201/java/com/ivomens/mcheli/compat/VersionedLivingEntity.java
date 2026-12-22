package com.ivomens.mcheli.compat;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

/**
 * {@link VersionedEntity} for the mod's living entities: the {@link LivingEntity} methods whose signatures differ
 * between Minecraft versions, handed to methods of the mod's own. This is the 1.20.1 half.
 *
 * <ul>
 *   <li>Synched data, as in {@link VersionedEntity}: subclasses override {@link #defineData()}, after
 *   {@code LivingEntity}'s own definitions.</li>
 *   <li>Size: 1.20.1 asks {@code getDimensions(Pose)}, which {@code LivingEntity} answers with the sleeping size
 *   or the type's size scaled; 1.21.1 asks {@code getDefaultDimensions(Pose)} for the unscaled size. Subclasses
 *   override {@link #defaultDimensions}, which is scaled here as {@code LivingEntity} would.</li>
 *   <li>Dimension travel: 1.20.1's {@code canChangeDimensions} takes no levels. Subclasses override
 *   {@link #staysInDimension()}.</li>
 * </ul>
 */
public abstract class VersionedLivingEntity extends LivingEntity {

    protected VersionedLivingEntity(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected final void defineSynchedData() {
        super.defineSynchedData();
        this.defineData();
    }

    /**
     * Defines this entity's synched data with {@link #define}, after {@code LivingEntity}'s. Called once, from the
     * {@code Entity} constructor, before the subclass's fields are initialised.
     */
    protected void defineData() {
    }

    /** Defines one synched value with its initial value; only from {@link #defineData()}. */
    protected final <T> void define(EntityDataAccessor<T> accessor, T value) {
        this.entityData.define(accessor, value);
    }

    @Override
    public final @NotNull EntityDimensions getDimensions(@NotNull Pose pose) {
        return pose == Pose.SLEEPING ? super.getDimensions(pose) : this.defaultDimensions(pose).scale(this.getScale());
    }

    /** The size in a pose, before {@code LivingEntity} scales it. */
    protected @NotNull EntityDimensions defaultDimensions(@NotNull Pose pose) {
        return this.getType().getDimensions();
    }

    @Override
    public final boolean canChangeDimensions() {
        return !this.staysInDimension() && super.canChangeDimensions();
    }

    /** True when portals never take this entity to another dimension. */
    protected boolean staysInDimension() {
        return false;
    }
}
