package com.ivomens.mcheli.fabric.mixin.compat;

import com.ivomens.mcheli.fabric.extension.RepairableItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RepairItemRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Two damaged items combine in the crafting grid only if both are repairable, as NeoForge checks. 1.20.5 checks a pair
 * in {@code canCombine}; 1.20.1 does it inline in {@code matches} and {@code assemble}. This is the 1.21.1 half.
 */
@Mixin(RepairItemRecipe.class)
abstract class RepairItemRecipeMixin {

    @Inject(method = "canCombine", at = @At("RETURN"), cancellable = true)
    private static void mcheli$onlyRepairable(ItemStack first, ItemStack second, CallbackInfoReturnable<Boolean> cir) {
        if (cir.getReturnValueZ() && !(RepairableItem.isRepairable(first) && RepairableItem.isRepairable(second))) {
            cir.setReturnValue(false);
        }
    }
}
