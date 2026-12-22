package com.ivomens.mcheli.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * The mod's dispenser behaviour base; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.2). The dispenser is
 * an interface in {@code core} with getters on 1.20.1 and a {@code BlockSource} record in
 * {@code core.dispenser} on 1.21.1 (1.20.2); the mod's behaviours get its level, position and state instead.
 */
public abstract class VersionedDispenseBehavior extends DefaultDispenseItemBehavior {

    @Override
    protected final @NotNull ItemStack execute(@NotNull BlockSource source, @NotNull ItemStack stack) {
        return dispenseFrom(source.getLevel(), source.getPos(), source.getBlockState(), stack);
    }

    /**
     * Dispenses one of {@code stack} from the dispenser at {@code pos}.
     *
     * @return what stays in the dispenser's slot
     */
    protected abstract ItemStack dispenseFrom(ServerLevel level, BlockPos pos, BlockState state, ItemStack stack);
}
