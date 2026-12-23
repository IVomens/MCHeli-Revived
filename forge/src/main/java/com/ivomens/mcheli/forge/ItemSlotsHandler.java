package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.entity.InventoryEntity;
import com.ivomens.mcheli.entity.ItemSlots;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;

/**
 * An entity's {@link ItemSlots} as a Forge item handler, for hoppers, pipes and other mods' inventories. Forge
 * caches a capability, and the entity may swap its slots when resized, so every call goes to the current ones
 * (NeoForge wraps the current slots on every query to the same effect).
 */
record ItemSlotsHandler(InventoryEntity entity) implements IItemHandlerModifiable {

    private ItemSlots slots() {
        return this.entity.getInventory();
    }

    @Override
    public int getSlots() {
        return slots().getSlots();
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        return slots().getStackInSlot(slot);
    }

    @Override
    public void setStackInSlot(int slot, ItemStack stack) {
        slots().setStackInSlot(slot, stack);
    }

    @Override
    public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return slots().insertItem(slot, stack, simulate);
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        return slots().extractItem(slot, amount, simulate);
    }

    @Override
    public int getSlotLimit(int slot) {
        return slots().getSlotLimit(slot);
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        return slots().isItemValid(slot, stack);
    }
}
