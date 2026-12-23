package com.ivomens.mcheli.fabric.mixin.compat.client;

import com.ivomens.mcheli.fabric.client.event.McheliClientEvents;
import com.ivomens.mcheli.setup.CommonEventHooks;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The client hooks NeoForge patches into {@code Minecraft} whose targets differ between the versions: the render
 * frame around the game renderer (1.21.1 renders from a {@code DeltaTracker}, 1.20.1 from a partial tick) and the
 * client level unload (1.21.1: {@code setLevel}, {@code disconnect(Screen, boolean)}, {@code clearClientLevel};
 * 1.20.1: {@code setLevel}, {@code clearLevel(Screen)}, which {@code clearLevel()} calls). The frame's partial tick
 * is the one the game renderer is given, the paused one while the game is paused, as 1.21.1's frame event has it.
 * This is the 1.20.1 half.
 */
@Mixin(Minecraft.class)
abstract class MinecraftFrameMixin {

    @WrapOperation(method = "runTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;render(FJZ)V"))
    private void mcheli$frame(GameRenderer renderer, float partialTick, long nanos, boolean renderLevel,
                              Operation<Void> original) {
        McheliClientEvents.FRAME_START.invoker().onFrame(partialTick);
        original.call(renderer, partialTick, nanos, renderLevel);
        McheliClientEvents.FRAME_END.invoker().onFrame(partialTick);
    }

    /** NeoForge unloads the old client level when another replaces it and when the player leaves the world. */
    @Inject(method = {"setLevel", "clearLevel(Lnet/minecraft/client/gui/screens/Screen;)V"}, at = @At("HEAD"))
    private void mcheli$levelUnload(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.level != null) {
            CommonEventHooks.onLevelUnload(minecraft.level);
        }
    }
}
