package com.ivomens.mcheli.compat;

import net.minecraft.core.Holder;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import java.util.List;

/**
 * Which of the mod's items an enchantment applies to, for the items' enchantment hooks.
 *
 * <p>Minecraft 1.21.1: an enchantment lists its items in two item tags, the supported items (anvil, books,
 * commands) and the primary items (the enchanting table). None of the bundled tags lists an MCHeli item; a data
 * pack may add one.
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

    /** The enchantments a book (or any stack) would apply in an anvil. */
    public static List<Enchantment> stored(ItemStack book) {
        return EnchantmentHelper.getEnchantmentsForCrafting(book).keySet().stream().map(Holder::value).toList();
    }
}
