package com.ivomens.mcheli.compat;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * Which items an enchantment applies to.
 *
 * <p>Minecraft 1.20.1: an enchantment has one category of items, which decides both what it can be put on and
 * what the enchanting table offers it for. The categories are wider than 1.21.1's tags: every damageable item is
 * {@code BREAKABLE}, so Unbreaking and Mending accept any of the mod's damageable items here unless the item's
 * own enchantment hooks refuse them.
 */
public final class Enchantments {

    private Enchantments() {
    }

    /** Whether the enchantment can be put on the stack at all (anvil, books, commands). */
    public static boolean isSupportedItem(Enchantment enchantment, ItemStack stack) {
        return enchantment.canEnchant(stack);
    }

    /** Whether the enchanting table offers the enchantment for the stack. */
    public static boolean isPrimaryItem(Enchantment enchantment, ItemStack stack) {
        return enchantment.canEnchant(stack);
    }
}
