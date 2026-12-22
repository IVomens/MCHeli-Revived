package com.ivomens.mcheli.gametest.compat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

/**
 * Right clicks on blocks in the game tests; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.2). The block's
 * own reaction to a click with the main hand is {@code BlockState.useWithoutItem} on 1.21.1 and
 * {@code BlockState.use} with a hand on 1.20.1.
 */
public final class BlockClicks {

    private BlockClicks() {
    }

    /** The block's reaction to {@code player} right-clicking it with the main hand, items aside. */
    public static InteractionResult useWithMainHand(BlockState state, Level level, Player player, BlockHitResult hit) {
        return state.use(level, player, InteractionHand.MAIN_HAND, hit);
    }
}
