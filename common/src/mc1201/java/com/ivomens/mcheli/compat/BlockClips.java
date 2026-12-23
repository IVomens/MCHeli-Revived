package com.ivomens.mcheli.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

import javax.annotation.Nullable;

/**
 * Block ray traces that may have no entity to take the collision context from.
 *
 * <p>Minecraft 1.20.1: a {@link ClipContext} only takes an entity, and a null one fails, so a trace without an
 * entity walks the blocks itself with {@link CollisionContext#empty()}: the same walk and the same hit as
 * {@code BlockGetter.clip} with {@code Block.COLLIDER} and {@code Fluid.NONE} (no fluid shape can be nearer).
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
        if (entity != null) {
            return level.clip(new ClipContext(from, to, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, entity));
        }
        return BlockGetter.traverseBlocks(from, to, level, (BlockGetter blocks, BlockPos pos) -> {
            BlockState state = blocks.getBlockState(pos);
            return blocks.clipWithInteractionOverride(from, to, pos,
                    state.getCollisionShape(blocks, pos, CollisionContext.empty()), state);
        }, blocks -> {
            Vec3 back = from.subtract(to);
            return BlockHitResult.miss(to, Direction.getNearest(back.x, back.y, back.z), BlockPos.containing(to));
        });
    }
}
