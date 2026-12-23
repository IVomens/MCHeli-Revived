package com.ivomens.mcheli.fabric.mixin.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import net.minecraft.client.gui.Gui;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Vanilla HUD parts MCHeli hides while riding, as on NeoForge: the crosshair and the player's health, armor, food
 * and air (and the boss bars, see {@code BossHealthOverlayMixin}). MCHeli's own HUD layers, the GUI start and end
 * hooks and the camera overlays are drawn by the GUI of each Minecraft version differently, and are in
 * {@code mixin.compat.client.GuiLayersMixin}.
 */
@Mixin(Gui.class)
abstract class GuiMixin {

    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void mcheli$hideCrosshair(CallbackInfo ci) {
        if (ClientEventHooks.hidesVanillaHud()) {
            ci.cancel();
        }
    }

    @Inject(method = "renderPlayerHealth", at = @At("HEAD"), cancellable = true)
    private void mcheli$hidePlayerStatus(CallbackInfo ci) {
        if (ClientEventHooks.hidesVanillaHud()) {
            ci.cancel();
        }
    }
}
