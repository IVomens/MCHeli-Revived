package com.ivomens.mcheli.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import javax.annotation.Nullable;

/**
 * Block ray traces that may have no entity to take the collision context from.
 *
 * <p>Minecraft 1.21.1: a {@link ClipContext} takes a collision context directly, so a trace without an entity
 * uses {@link CollisionContext#empty()}.
 */
public final class BlockClips {

    private BlockClips() {
    }

    /**
     * The first block whose collision shape the segment hits, fluids ignored, as {@code level.clip} with
     * {@code Block.COLLIDER} and {@code Fluid.NONE}; the shapes are those {@code entity} collides with, or the
     * entity-free ones when it is null.
     */
    public static BlockHitResult collider(Level level, Vec3 from, Vec3 to, @Nullable Entity entity) {
        return level.clip(entity != null
                ? new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity)
                : new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
    }
}
