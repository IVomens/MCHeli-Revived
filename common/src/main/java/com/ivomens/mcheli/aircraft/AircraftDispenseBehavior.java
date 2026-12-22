package com.ivomens.mcheli.aircraft;

import com.ivomens.mcheli.compat.VersionedDispenseBehavior;
import com.ivomens.mcheli.vehicle.world.VehicleLimits;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

/**
 * Dispensers place aircraft two blocks in front of them (creative-only aircraft and UAVs excepted), within
 * the server's vehicle limits. A dispensed vehicle has no owner.
 */
public class AircraftDispenseBehavior extends VersionedDispenseBehavior {

    @Override
    protected @NotNull ItemStack dispenseFrom(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state,
                                              @NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof AircraftItem item)) {
            return stack;
        }
        Direction facing = state.getValue(DispenserBlock.FACING);
        int x = (int) (pos.getX() + facing.getStepX() * 2.0);
        int y = (int) (pos.getY() + facing.getStepY() * 2.0);
        int z = (int) (pos.getZ() + facing.getStepZ() * 2.0);
        AircraftEntity aircraft = item.onTileClick(stack, level, 0.0F, x, y, z);
        if (aircraft != null && aircraft.spec() != null && !aircraft.spec().file().creativeOnly()
                && !aircraft.isUAV() && VehicleLimits.refusal(level, null, aircraft).isEmpty()) {
            VehicleItemData.read(stack, aircraft);
            level.addFreshEntity(aircraft);
            stack.shrink(1);
        }
        return stack;
    }
}
