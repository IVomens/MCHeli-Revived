package com.ivomens.mcheli.compat;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Which items an enchantment applies to.
 *
 * <p>Minecraft 1.21.1: an enchantment lists its items in two item tags, the supported items (anvil and books)
 * and the primary items (the enchanting table).
 */
public final class Enchantments {

    private Enchantments() {
    }

    /** Whether the enchantment can be put on the stack at all (anvil, books, commands). */
    public static boolean isSupportedItem(Enchantment enchantment, ItemStack stack) {
        return enchantment.isSupportedItem(stack);
    }

    /** Whether the enchanting table offers the enchantment for the stack. */
    public static boolean isPrimaryItem(Enchantment enchantment, ItemStack stack) {
        return enchantment.isPrimaryItem(stack);
    }
}
