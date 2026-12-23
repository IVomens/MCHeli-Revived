package com.ivomens.mcheli.compat;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.List;

/**
 * Which of the mod's items an enchantment applies to, for the items' enchantment hooks.
 *
 * <p>Minecraft 1.20.1: an enchantment has no list of items, only a category, a wider rule that 1.21.1 replaced
 * with item tags ({@code BREAKABLE} is every damageable item). 1.21.1's bundled tags list no MCHeli item, so here
 * no enchantment applies to one either, and the mod's items take the same enchantments (none) on both versions.
 * Only ask about the mod's own items: for a vanilla item the answer would not be vanilla's.
 */
public final class Enchantments {

    private Enchantments() {
    }

    /** Whether the enchantment can be put on the stack at all (anvil, books, commands). */
    public static boolean isSupportedItem(Enchantment enchantment, ItemStack stack) {
        return false;
    }

    /** Whether the enchanting table offers the enchantment for the stack. */
    public static boolean isPrimaryItem(Enchantment enchantment, ItemStack stack) {
        return false;
    }

    /** The enchantments a book (or any stack) would apply in an anvil. */
    public static List<Enchantment> stored(ItemStack book) {
        return List.copyOf(EnchantmentHelper.getEnchantments(book).keySet());
    }
}
