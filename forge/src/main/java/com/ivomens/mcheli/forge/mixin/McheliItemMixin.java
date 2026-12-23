package com.ivomens.mcheli.forge.mixin;

import com.ivomens.mcheli.util.McheliItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import org.spongepowered.asm.mixin.Mixin;

/**
 * MCHeli's items take no enchantments, as on NeoForge 1.21.1, where {@code McheliItem} answers NeoForge's
 * {@code supportsEnchantment} and {@code isPrimaryItemFor} with false and vanilla's enchantable item tags list none
 * of them. Forge 1.20.1 asks other methods, which the shared code cannot override: without these the wrench (a
 * damageable, enchantable item) would take Unbreaking and Mending at the table, from books and in the anvil.
 * The methods are Forge's own ({@code IForgeItem}), so they have no SRG names.
 */
@Mixin(value = McheliItem.class, remap = false)
abstract class McheliItemMixin {

    /** The enchanting table, and the anvil through {@code Enchantment.canEnchant}. */
    public boolean canApplyAtEnchantingTable(ItemStack stack, Enchantment enchantment) {
        return false;
    }

    /** Enchanted books in the anvil. */
    public boolean isBookEnchantable(ItemStack stack, ItemStack book) {
        return false;
    }
}
