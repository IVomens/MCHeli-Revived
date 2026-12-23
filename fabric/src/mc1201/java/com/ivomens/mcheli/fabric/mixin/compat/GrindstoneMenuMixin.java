package com.ivomens.mcheli.fabric.mixin.compat;

import com.ivomens.mcheli.fabric.extension.RepairableItem;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.world.inventory.GrindstoneMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * The grindstone repairs two items into one only if they are repairable, and keeps the first item's
 * damage when the second is not, as NeoForge does.
 * <p>
 * 1.20.5 moved the repair into {@code mergeItems}; 1.20.1 does it inline in {@code createResult}: it asks whether the
 * merged copy of the first item is damageable, computes the repaired damage and hands it to {@code removeNonCurses}.
 * Two items that are damageable but not repairable are treated as 1.21.1 treats them, as items without durability: two
 * equal ones would stack into one, which a stack size of one refuses (1.21.1 checks the size there, 1.20.1 does not).
 * This is the 1.20.1 half.
 */
@Mixin(GrindstoneMenu.class)
abstract class GrindstoneMenuMixin {

    @WrapOperation(method = "createResult", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;isDamageableItem()Z", ordinal = 0))
    private boolean mcheli$onlyRepairable(ItemStack merged, Operation<Boolean> original) {
        return original.call(merged) && RepairableItem.isRepairable(merged);
    }

    @ModifyExpressionValue(method = "createResult", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/ItemStack;matches(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemStack;)Z"))
    private boolean mcheli$unrepairableDoNotStack(boolean matches, @Local(ordinal = 0) ItemStack input) {
        return matches && !(input.isDamageableItem() && input.getMaxStackSize() < 2);
    }

    @ModifyArg(method = "createResult", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/inventory/GrindstoneMenu;removeNonCurses(Lnet/minecraft/world/item/ItemStack;II)Lnet/minecraft/world/item/ItemStack;"),
            index = 1)
    private int mcheli$keepDamage(int damage, @Local(ordinal = 0) ItemStack input,
                                  @Local(ordinal = 1) ItemStack additional, @Local(ordinal = 2) ItemStack result) {
        boolean merged = !input.isEmpty() && !additional.isEmpty();
        if (merged && result.isDamageableItem() && !RepairableItem.isRepairable(additional)) {
            return input.getDamageValue();
        }
        return damage;
    }
}
