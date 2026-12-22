package com.ivomens.mcheli.mixin.compat;

import com.ivomens.mcheli.aircraft.AircraftEntity;
import com.ivomens.mcheli.util.Terrain;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import javax.annotation.Nullable;
import java.util.List;

/**
 * A vehicle's block collision finds nothing where every block around its move is air, which is where flying
 * vehicles spend their time; the search over those blocks is skipped there. Every other case, and every other
 * entity, gets vanilla's search. (The aircraft's extra collision boxes are added in {@code mixin.MixinEntity}.)
 * <p>
 * This is the 1.20.1 half (docs/PORT_1_20_1.md §5.2): 1.20.1 has no {@code collectColliders}; the same
 * search, with the same entity and box, is in the static {@code collideBoundingBox}, which {@code Entity.collide}
 * calls for the move and for each step-up try (1.21.1 collects the step-up's colliders once, for all tries).
 */
@Mixin(Entity.class)
public abstract class MixinEntityCollision {

    @WrapOperation(method = "collideBoundingBox",
            at = @At(value = "INVOKE",
                    target = "Lnet/minecraft/world/level/Level;getBlockCollisions(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/AABB;)Ljava/lang/Iterable;"))
    private static Iterable<VoxelShape> mcheli$skipOpenAir(Level level, @Nullable Entity entity, AABB box,
            Operation<Iterable<VoxelShape>> op) {
        if (entity instanceof AircraftEntity && Terrain.isOnlyAirAround(level, box)) {
            return List.of();
        }
        return op.call(level, entity, box);
    }
}
