package com.ivomens.mcheli.forge.mixin;

import com.ivomens.mcheli.setup.CommonEventHooks;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalFloatRef;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * NeoForge's {@code LivingIncomingDamageEvent}, which the NeoForge module listens to and Forge 1.20.1 lacks:
 * Forge's {@code LivingAttackEvent} can only cancel, and its {@code LivingHurtEvent} comes after blocking and the
 * invulnerability time. MCHeli scales the damage of crew members, so the hook runs where NeoForge fires its event:
 * past the invulnerability, side, death and fire resistance checks, before anything else uses the amount.
 */
@Mixin(LivingEntity.class)
abstract class LivingEntityMixin {

    @Inject(method = "hurt", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;isSleeping()Z",
            ordinal = 0), cancellable = true)
    private void mcheli$incomingDamage(DamageSource source, float originalAmount, CallbackInfoReturnable<Boolean> cir,
                                       @Local(argsOnly = true) LocalFloatRef amount) {
        float result = CommonEventHooks.onLivingIncomingDamage((LivingEntity) (Object) this, source, amount.get());
        if (Float.isNaN(result)) {
            cir.setReturnValue(false);
        } else if (result != amount.get()) {
            amount.set(result);
        }
    }
}
