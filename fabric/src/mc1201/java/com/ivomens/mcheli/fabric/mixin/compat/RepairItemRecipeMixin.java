package com.ivomens.mcheli.fabric.mixin.compat;

import com.ivomens.mcheli.fabric.extension.RepairableItem;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.inventory.CraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Two damaged items combine in the crafting grid only if both are repairable, as NeoForge checks. 1.20.5 checks a pair
 * in {@code canCombine}; 1.20.1 does it inline in {@code matches} and {@code assemble}, so their results are refused
 * when the grid's two items are not both repairable. This is the 1.20.1 half.
 */
@Mixin(RepairItemRecipe.class)
abstract class RepairItemRecipeMixin {

    @ModifyReturnValue(method = "matches(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/world/level/Level;)Z",
            at = @At("RETURN"))
    private boolean mcheli$matchesOnlyRepairable(boolean matches, CraftingContainer container) {
        return matches && mcheli$allRepairable(container);
    }

    @ModifyReturnValue(method = "assemble(Lnet/minecraft/world/inventory/CraftingContainer;Lnet/minecraft/core/RegistryAccess;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN"))
    private ItemStack mcheli$assembleOnlyRepairable(ItemStack result, CraftingContainer container) {
        return result.isEmpty() || mcheli$allRepairable(container) ? result : ItemStack.EMPTY;
    }

    /** Whether every item in the grid is repairable (a recipe that matched holds exactly two). */
    @Unique
    private static boolean mcheli$allRepairable(CraftingContainer container) {
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack stack = container.getItem(i);
            if (!stack.isEmpty() && !RepairableItem.isRepairable(stack)) {
                return false;
            }
        }
        return true;
    }
}
