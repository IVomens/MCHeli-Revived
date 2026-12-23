package com.ivomens.mcheli.fabric.mixin.client;

import com.ivomens.mcheli.setup.CommonEventHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import javax.annotation.Nullable;

/**
 * The client level tick NeoForge patches into {@code Minecraft}, around {@code ClientLevel.tick} (Fabric's client
 * world tick events wrap the entity tick instead). The render frame and the level unload, whose targets differ
 * between the Minecraft versions, are in {@code mixin.compat.client.MinecraftFrameMixin}.
 */
@Mixin(Minecraft.class)
abstract class MinecraftMixin {

    @Unique
    @Nullable
    private ClientLevel mcheli$level() {
        return ((Minecraft) (Object) this).level;
    }

    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;tick(Ljava/util/function/BooleanSupplier;)V"))
    private void mcheli$levelTickStart(CallbackInfo ci) {
        CommonEventHooks.onLevelTickStart(this.mcheli$level());
    }

    @Inject(method = "tick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/ClientLevel;tick(Ljava/util/function/BooleanSupplier;)V",
            shift = At.Shift.AFTER))
    private void mcheli$levelTickEnd(CallbackInfo ci) {
        CommonEventHooks.onLevelTickEnd(this.mcheli$level());
    }
}
