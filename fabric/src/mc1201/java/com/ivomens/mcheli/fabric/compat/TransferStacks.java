package com.ivomens.mcheli.fabric.compat;

import net.minecraft.world.item.ItemStack;

/**
 * Copying what a Transfer API storage wrote to a copy of a stack back onto the stack MCHeli handed in. 1.20.5+
 * stacks keep their data as components, applied as the copy's patch; 1.20.1 stacks keep it in their tag. This is
 * the 1.20.1 half.
 */
public final class TransferStacks {

    private TransferStacks() {
    }

    /** Gives {@code original} the data and the count of {@code written}, a changed copy of it. */
    public static void copyBack(ItemStack written, ItemStack original) {
        original.setTag(written.getTag() == null ? null : written.getTag().copy());
        original.setCount(written.getCount());
    }
}
