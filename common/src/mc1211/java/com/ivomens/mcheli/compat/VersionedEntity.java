package com.ivomens.mcheli.compat;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * The vanilla {@link Entity} methods whose signatures differ between Minecraft versions, implemented here and
 * handed to methods of the mod's own that are the same on every version. This is the 1.21.1 half; the 1.20.1
 * half implements the same methods with that version's signatures (docs/PORT_1_20_1.md §5.2).
 *
 * <ul>
 *   <li>Synched data: 1.21.1 collects the definitions in a {@code SynchedEntityData.Builder} passed to
 *   {@code defineSynchedData}, 1.20.1 defines them on {@code entityData} directly. Subclasses override
 *   {@link #defineData()} and call {@link #define}.</li>
 *   <li>Interpolation: {@code lerpTo} lost its teleport flag in 1.20.3, and the {@code lerpTarget} getters are
 *   1.20.3+. Subclasses override {@link #onLerp} and {@link #interpolationTargetX()} and its siblings.</li>
 *   <li>The spawn packet: 1.21.1 builds it from the {@code ServerEntity} tracker, 1.20.1 from the entity alone.
 *   Subclasses override {@link #addEntityPacket}.</li>
 *   <li>{@link #getRandom()} is on every entity since 1.20.5; 1.20.1 only has it on {@code LivingEntity}.</li>
 * </ul>
 *
 * The overrides are {@code final} and only forward, so the JIT inlines them; nothing is allocated.
 */
public abstract class VersionedEntity extends Entity {

    /** The definitions being collected, only while the {@code Entity} constructor defines the synched data. */
    private SynchedEntityData.Builder definitions;

    protected VersionedEntity(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Override
    protected final void defineSynchedData(SynchedEntityData.@NotNull Builder builder) {
        this.definitions = builder;
        this.defineData();
        this.definitions = null;
    }

    /**
     * Defines this entity's synched data with {@link #define}. Called once, from the {@code Entity} constructor,
     * before the subclass's fields are initialised. A subclass calls {@code super.defineData()} first.
     */
    protected void defineData() {
    }

    /** Defines one synched value with its initial value; only from {@link #defineData()}. */
    protected final <T> void define(EntityDataAccessor<T> accessor, T value) {
        this.definitions.define(accessor, value);
    }

    @Override
    public final void lerpTo(double x, double y, double z, float yRot, float xRot, int steps) {
        this.onLerp(x, y, z, yRot, xRot, steps);
    }

    /** A client receives a new position and rotation to move to over {@code steps} ticks. */
    protected void onLerp(double x, double y, double z, float yRot, float xRot, int steps) {
        super.lerpTo(x, y, z, yRot, xRot, steps);
    }

    @Override
    public final double lerpTargetX() {
        return this.interpolationTargetX();
    }

    @Override
    public final double lerpTargetY() {
        return this.interpolationTargetY();
    }

    @Override
    public final double lerpTargetZ() {
        return this.interpolationTargetZ();
    }

    /** Where {@link #onLerp} is moving this entity to; 1.20.1 does not ask, and uses the position instead. */
    protected double interpolationTargetX() {
        return super.lerpTargetX();
    }

    protected double interpolationTargetY() {
        return super.lerpTargetY();
    }

    protected double interpolationTargetZ() {
        return super.lerpTargetZ();
    }

    @Override
    public final @NotNull Packet<ClientGamePacketListener> getAddEntityPacket(@NotNull ServerEntity tracker) {
        return this.addEntityPacket(tracker);
    }

    /**
     * The packet that spawns this entity on a client. The tracker is the server's {@code ServerEntity} of this
     * entity; on 1.20.1, where vanilla asks without it, it is null unless the 1.20.1 server entity mixin
     * passes it.
     */
    public @NotNull Packet<ClientGamePacketListener> addEntityPacket(@Nullable ServerEntity tracker) {
        return super.getAddEntityPacket(tracker);
    }

    /**
     * The entity's own random source. This is vanilla's method on 1.21.1; it is declared here, without
     * {@code @Override}, because the 1.20.1 half adds it.
     */
    public final @NotNull RandomSource getRandom() {
        return this.random;
    }
}
