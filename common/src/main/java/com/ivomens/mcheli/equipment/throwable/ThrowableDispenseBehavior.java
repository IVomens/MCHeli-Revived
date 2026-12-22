package com.ivomens.mcheli.equipment.throwable;

import com.ivomens.mcheli.compat.VersionedDispenseBehavior;
import com.ivomens.mcheli.core.content.def.throwable.ThrowableDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

/** Dispensers throw grenades two blocks out of their face. */
public class ThrowableDispenseBehavior extends VersionedDispenseBehavior {

    @Override
    protected @NotNull ItemStack dispenseFrom(@NotNull ServerLevel level, @NotNull BlockPos pos, @NotNull BlockState state,
                                              @NotNull ItemStack stack) {
        if (!(stack.getItem() instanceof ThrowableItem)) {
            return stack;
        }
        ThrowableDefinition info = Throwables.get(stack.getItem()).orElse(null);
        if (info == null) {
            return stack;
        }
        Direction facing = state.getValue(DispenserBlock.FACING);
        Vec3 center = Vec3.atCenterOf(pos);
        double x = center.x + facing.getStepX() * 2.0;
        double y = center.y + facing.getStepY() * 2.0;
        double z = center.z + facing.getStepZ() * 2.0;
        level.playSound(null, x, y, z, SoundEvents.ARROW_SHOOT, SoundSource.BLOCKS, 0.5F,
                0.4F / (level.random.nextFloat() * 0.4F + 0.8F));
        ThrowableEntity entity = new ThrowableEntity(level, x, y, z);
        entity.setDeltaMovement(facing.getStepX() * info.dispenseAcceleration(),
                facing.getStepY() * info.dispenseAcceleration(),
                facing.getStepZ() * info.dispenseAcceleration());
        entity.setInfo(info);
        level.addFreshEntity(entity);
        stack.split(1);
        return stack;
    }
}
