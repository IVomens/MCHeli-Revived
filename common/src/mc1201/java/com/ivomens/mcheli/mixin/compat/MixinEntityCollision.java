package com.ivomens.mcheli.mixin.compat;

import com.google.common.collect.ImmutableList;
import com.ivomens.mcheli.aircraft.AircraftEntity;
import com.ivomens.mcheli.util.Terrain;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import it.unimi.dsi.fastutil.doubles.DoubleList;
import it.unimi.dsi.fastutil.floats.FloatArraySet;
import it.unimi.dsi.fastutil.floats.FloatArrays;
import it.unimi.dsi.fastutil.floats.FloatSet;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.border.WorldBorder;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A vehicle's block collision finds nothing where every block around its move is air, which is where flying
 * vehicles spend their time; the search over those blocks is skipped there. Every other case, and every other
 * entity, gets vanilla's search. (The aircraft's extra collision boxes are added in {@code mixin.MixinEntity}.)
 * <p>
 * This is the 1.20.1 half (docs/PORT_1_20_1.md §5.2): 1.20.1 has no {@code collectColliders}; the same
 * search, with the same entity and box, is in the static {@code collideBoundingBox}, which {@code Entity.collide}
 * calls for the move and for each step-up try.
 * <p>
 * The mod's vehicles also step up as on 1.21.1. 1.20.1 tries a step of the full step height whenever a horizontal
 * move on the ground is cut short, and takes it when it gets further; 1.21.1 collects the colliders around the step
 * once and tries only the heights of their tops, lowest first. The two differ: a move of less than 1e-7 on an axis,
 * which the collision drops, lets 1.20.1 step over open ground and keep it, so a slowing vehicle crept on; a step
 * onto a slab, a stair or a lower box than the full height lands differently. So the vehicles' step-up is 1.21.1's,
 * with this search's open-air skip applying to its colliders as {@code collectColliders} does on 1.21.1; every
 * other entity keeps 1.20.1's.
 */
@Mixin(Entity.class)
public abstract class MixinEntityCollision {

    @Shadow
    public abstract float maxUpStep();

    @Shadow
    public abstract boolean onGround();

    @Shadow
    public abstract Level level();

    /** The same on both versions. */
    @Shadow
    private static Vec3 collideWithShapes(Vec3 movement, AABB box, List<VoxelShape> shapes) {
        throw new AssertionError();
    }

    @WrapOperation(method = "collideBoundingBox",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/lang/Iterable;"))
    private static Iterable<VoxelShape> mcheli$skipOpenAir(Level level, @Nullable Entity entity, AABB box,
            Operation<Iterable<VoxelShape>> op) {
        return mcheli$blockCollisions(level, entity, box, op);
    }

    /**
     * From where 1.20.1's step-up starts (its first look at {@code onGround()}, the same where Forge reads its step
     * height instead of {@code maxUpStep()}): the vehicles take 1.21.1's (Entity.collide of 1.21.1, after the move).
     */
    @Inject(method = "collide", cancellable = true,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;onGround()Z", ordinal = 0))
    private void mcheli$stepUpAsNewer(Vec3 movement, CallbackInfoReturnable<Vec3> cir, @Local AABB box,
            @Local List<VoxelShape> entityShapes, @Local(ordinal = 1) Vec3 collided) {
        if ((Object) this instanceof AircraftEntity) {
            cir.setReturnValue(mcheli$stepUp(movement, box, entityShapes, collided));
        }
    }

    @Unique
    private Vec3 mcheli$stepUp(Vec3 movement, AABB box, List<VoxelShape> entityShapes, Vec3 collided) {
        boolean cutX = movement.x != collided.x;
        boolean cutY = movement.y != collided.y;
        boolean cutZ = movement.z != collided.z;
        boolean landed = cutY && movement.y < 0.0;
        float maxUpStep = maxUpStep();
        if (maxUpStep > 0.0F && (landed || onGround()) && (cutX || cutZ)) {
            AABB start = landed ? box.move(0.0, collided.y, 0.0) : box;
            AABB around = start.expandTowards(movement.x, maxUpStep, movement.z);
            if (!landed) {
                around = around.expandTowards(0.0, -1.0E-5F, 0.0);
            }
            List<VoxelShape> colliders = mcheli$colliders((Entity) (Object) this, level(), entityShapes, around);
            for (float height : mcheli$stepHeights(start, colliders, maxUpStep, (float) collided.y)) {
                Vec3 stepped = collideWithShapes(new Vec3(movement.x, height, movement.z), start, colliders);
                if (stepped.horizontalDistanceSqr() > collided.horizontalDistanceSqr()) {
                    return stepped.add(0.0, -(box.minY - start.minY), 0.0);
                }
            }
        }
        return collided;
    }

    /** 1.21.1's {@code Entity.collectColliders}, with the open-air skip. */
    @Unique
    private static List<VoxelShape> mcheli$colliders(Entity entity, Level level, List<VoxelShape> entityShapes,
            AABB box) {
        ImmutableList.Builder<VoxelShape> builder = ImmutableList.builderWithExpectedSize(entityShapes.size() + 1);
        if (!entityShapes.isEmpty()) {
            builder.addAll(entityShapes);
        }
        WorldBorder border = level.getWorldBorder();
        if (border.isInsideCloseToBorder(entity, box)) {
            builder.add(border.getCollisionShape());
        }
        builder.addAll(mcheli$blockCollisions(level, entity, box, null));
        return builder.build();
    }

    @Unique
    private static Iterable<VoxelShape> mcheli$blockCollisions(Level level, @Nullable Entity entity, AABB box,
            @Nullable Operation<Iterable<VoxelShape>> op) {
        if (entity instanceof AircraftEntity && Terrain.isOnlyAirAround(level, box)) {
            return List.of();
        }
        return op != null ? op.call(level, entity, box) : level.getBlockCollisions(entity, box);
    }

    /** 1.21.1's {@code Entity.collectCandidateStepUpHeights}: the colliders' tops within reach, lowest first. */
    @Unique
    private static float[] mcheli$stepHeights(AABB box, List<VoxelShape> colliders, float maxUpStep, float skipped) {
        FloatSet heights = new FloatArraySet(4);
        for (VoxelShape shape : colliders) {
            DoubleList coords = shape.getCoords(Direction.Axis.Y);
            for (int i = 0; i < coords.size(); i++) {
                float height = (float) (coords.getDouble(i) - box.minY);
                if (!(height < 0.0F) && height != skipped) {
                    if (height > maxUpStep) {
                        break;
                    }
                    heights.add(height);
                }
            }
        }
        float[] sorted = heights.toFloatArray();
        FloatArrays.unstableSort(sorted);
        return sorted;
    }

}
