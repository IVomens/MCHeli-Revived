package com.ivomens.mcheli.compat;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

/**
 * {@link VersionedBlock} for blocks with a block entity: the same methods on {@code BaseEntityBlock};
 * this is the 1.21.1 half (docs/PORT_1_20_1.md §5.2).
 */
public abstract class VersionedEntityBlock extends BaseEntityBlock {

    protected VersionedEntityBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** The block's codec: see {@link BlockCodecs}. Not used on 1.20.1. */
    protected abstract MapCodec<? extends BaseEntityBlock> codec();

    @Override
    protected final @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, @NotNull Level level,
                                                              @NotNull BlockPos pos, @NotNull Player player,
                                                              @NotNull BlockHitResult hit) {
        return useBlock(state, level, pos, player, hit);
    }

    /**
     * A right click on the block with the main hand that the held item did not use first; vanilla
     * passes it on to the item.
     */
    protected InteractionResult useBlock(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        return InteractionResult.PASS;
    }

    @Override
    public final @NotNull ItemStack getCloneItemStack(@NotNull LevelReader level, @NotNull BlockPos pos,
                                                      @NotNull BlockState state) {
        return cloneItemStack(state);
    }

    /** The stack the pick-block key gives for the block: vanilla gives the block's own item. */
    public ItemStack cloneItemStack(BlockState state) {
        return new ItemStack(this);
    }
}
