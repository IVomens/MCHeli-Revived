package com.ivomens.mcheli.fabric.mixin.compat.client;

import com.ivomens.mcheli.fabric.client.event.McheliClientEvents;
import com.ivomens.mcheli.setup.CommonEventHooks;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The client hooks NeoForge patches into {@code Minecraft} whose targets differ between the versions: the render
 * frame around the game renderer (1.21.1 renders from a {@code DeltaTracker}, 1.20.1 from a partial tick) and the
 * client level unload (1.21.1: {@code setLevel}, {@code disconnect(Screen, boolean)}, {@code clearClientLevel};
 * 1.20.1: {@code setLevel}, {@code clearLevel(Screen)}). This is the 1.21.1 half.
 */
@Mixin(Minecraft.class)
abstract class MinecraftFrameMixin {

    @Shadow
    @Final
    private DeltaTracker.Timer timer;

    @Inject(method = "runTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V"))
    private void mcheli$frameStart(boolean renderLevel, CallbackInfo ci) {
        McheliClientEvents.FRAME_START.invoker().onFrame(this.timer.getGameTimeDeltaPartialTick(true));
    }

    @Inject(method = "runTick", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/GameRenderer;render(Lnet/minecraft/client/DeltaTracker;Z)V",
            shift = At.Shift.AFTER))
    private void mcheli$frameEnd(boolean renderLevel, CallbackInfo ci) {
        McheliClientEvents.FRAME_END.invoker().onFrame(this.timer.getGameTimeDeltaPartialTick(true));
    }

    /** NeoForge unloads the old client level when another replaces it and when the player leaves the world. */
    @Inject(method = {"setLevel", "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", "clearClientLevel"},
            at = @At("HEAD"))
    private void mcheli$levelUnload(CallbackInfo ci) {
        Minecraft minecraft = (Minecraft) (Object) this;
        if (minecraft.level != null) {
            CommonEventHooks.onLevelUnload(minecraft.level);
        }
    }
}
