package com.ivomens.mcheli.gametest.forge;

import com.ivomens.mcheli.gametest.ExposedStorage;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;

import javax.annotation.Nullable;

/** The entity item and fluid handler capabilities. */
public class ForgeExposedStorage implements ExposedStorage {

    @Nullable
    @Override
    public Slots items(Entity entity) {
        IItemHandler handler = entity.getCapability(ForgeCapabilities.ITEM_HANDLER).orElse(null);
        return handler == null ? null : new Slots() {
            @Override
            public int size() {
                return handler.getSlots();
            }

            @Override
            public ItemStack get(int slot) {
                return handler.getStackInSlot(slot);
            }

            @Override
            public ItemStack insert(int slot, ItemStack stack) {
                return handler.insertItem(slot, stack, false);
            }
        };
    }

    @Nullable
    @Override
    public Tank fluids(Entity entity) {
        IFluidHandler handler = entity.getCapability(ForgeCapabilities.FLUID_HANDLER, null).orElse(null);
        return handler == null ? null : new Tank() {
            @Override
            public int amount() {
                return handler.getFluidInTank(0).getAmount();
            }

            @Override
            public int fill(Fluid fluid, int millibuckets, boolean simulate) {
                return handler.fill(new FluidStack(fluid, millibuckets),
                        simulate ? IFluidHandler.FluidAction.SIMULATE : IFluidHandler.FluidAction.EXECUTE);
            }
        };
    }
}
