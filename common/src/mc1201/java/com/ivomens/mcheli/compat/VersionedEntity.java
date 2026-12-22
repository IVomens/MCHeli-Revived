package com.ivomens.mcheli.compat;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The vanilla {@link Entity} methods whose signatures differ between Minecraft versions, implemented here and
 * handed to methods of the mod's own that are the same on every version. This is the 1.20.1 half; the 1.21.1
 * half implements the same methods with that version's signatures (docs/PORT_1_20_1.md §5.2).
 *
 * <ul>
 *   <li>Synched data: 1.20.1 defines it on {@code entityData} directly from {@code defineSynchedData()}, 1.21.1
 *   collects it in a {@code SynchedEntityData.Builder}. Subclasses override {@link #defineData()} and call
 *   {@link #define}.</li>
 *   <li>Interpolation: 1.20.1's {@code lerpTo} has a teleport flag, which {@code Entity}'s own {@code lerpTo}
 *   ignores as {@link #onLerp} does, and there are no {@code lerpTarget} getters: a client that gets a
 *   rotation-only move packet interpolates towards the current position instead of the last target.
 *   Subclasses override {@link #onLerp}; the {@link #interpolationTargetX()} family is not asked on 1.20.1.</li>
 *   <li>The spawn packet: 1.20.1 builds it without the {@code ServerEntity} tracker, so {@link #addEntityPacket}
 *   gets null unless the 1.20.1 server entity mixin passes the tracker.</li>
 *   <li>{@link #getRandom()}: 1.20.1 only has it on {@code LivingEntity}, while every entity has the same
 *   {@code random} field, so the seeded sequences are those of 1.21.1.</li>
 * </ul>
 *
 * The overrides are {@code final} and only forward, so the JIT inlines them; nothing is allocated.
 */
public abstract class VersionedEntity extends Entity {

    protected VersionedEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected final void defineSynchedData() {
        this.defineData();
    }

    /**
     * Defines this entity's synched data with {@link #define}. Called once, from the {@code Entity} constructor,
     * before the subclass's fields are initialised. A subclass calls {@code super.defineData()} first.
     */
    protected void defineData() {
    }

    /** Defines one synched value with its initial value; only from {@link #defineData()}. */
    protected final <T> void define(EntityDataAccessor<T> accessor, T value) {
        this.entityData.define(accessor, value);
    }

    @Override
    public final void lerpTo(double x, double y, double z, float yRot, float xRot, int steps, boolean teleport) {
        this.onLerp(x, y, z, yRot, xRot, steps);
    }

    /** A client receives a new position and rotation to move to over {@code steps} ticks. */
    protected void onLerp(double x, double y, double z, float yRot, float xRot, int steps) {
        super.lerpTo(x, y, z, yRot, xRot, steps, false);
    }

    /** Where {@link #onLerp} is moving this entity to; 1.20.1 does not ask, and uses the position instead. */
    protected double interpolationTargetX() {
        return this.getX();
    }

    protected double interpolationTargetY() {
        return this.getY();
    }

    protected double interpolationTargetZ() {
        return this.getZ();
    }

    @Override
    public final @NotNull Packet<ClientGamePacketListener> getAddEntityPacket() {
        return this.addEntityPacket(null);
    }

    /**
     * The packet that spawns this entity on a client. The tracker is the server's {@code ServerEntity} of this
     * entity; on 1.20.1, where vanilla asks without it, it is null unless the 1.20.1 server entity mixin
     * passes it.
     */
    public @NotNull Packet<ClientGamePacketListener> addEntityPacket(@Nullable ServerEntity tracker) {
        return super.getAddEntityPacket();
    }

    /** The entity's own random source, which 1.21.1 offers on every entity and 1.20.1 only on living ones. */
    public final @NotNull RandomSource getRandom() {
        return this.random;
    }
}
