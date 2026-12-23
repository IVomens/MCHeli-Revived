package com.ivomens.mcheli.fabric.mixin.compat.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import com.ivomens.mcheli.setup.client.HudLayers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The HUD the way NeoForge's GUI layers draw it on 1.21.1. MCHeli's two layers are drawn right after the vanilla
 * camera overlays (before the hotbar) and right after the chat, where NeoForge registers them, and only while the GUI
 * is shown, as 1.21.1's layers are. While riding, the camera overlays (vignette, spyglass, pumpkin, powder snow and
 * portal) are skipped, as NeoForge hides that layer. The GUI start and end hooks wrap the whole GUI as NeoForge's
 * {@code RenderGuiEvent} does.
 * <p>
 * 1.20.5 split the GUI into layers ({@code LayeredDraw}) with {@code renderCameraOverlays} and {@code renderChat};
 * 1.20.1's {@code Gui.render} draws everything in one method from a partial tick, with no depth step between the
 * parts (Forge 1.20.1's GUI overlays have none either), so the HUD is drawn at the depth the GUI is at. The partial
 * tick is the one the GUI is given, the paused one while the game is paused, as on 1.21.1. This is the 1.20.1 half.
 */
@Mixin(Gui.class)
abstract class GuiLayersMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "render", at = @At("HEAD"))
    private void mcheli$guiStart(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        ClientEventHooks.onRenderGuiStart();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void mcheli$guiEnd(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        ClientEventHooks.onRenderGuiEnd();
        ClientEventHooks.onRenderGuiOverlay(graphics);
    }

    /** The camera overlays end where the hotbar's game mode check starts. */
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;getPlayerMode()Lnet/minecraft/world/level/GameType;",
            ordinal = 0))
    private void mcheli$hudAfterCameraOverlays(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        if (!this.minecraft.options.hideGui) {
            HudLayers.renderHud(graphics, partialTick);
        }
    }

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/components/ChatComponent;render(Lnet/minecraft/client/gui/GuiGraphics;III)V",
            shift = At.Shift.AFTER))
    private void mcheli$hudTopAfterChat(GuiGraphics graphics, float partialTick, CallbackInfo ci) {
        HudLayers.renderTop(graphics, partialTick);
    }

    @Inject(method = {"renderVignette", "renderSpyglassOverlay", "renderTextureOverlay", "renderPortalOverlay"},
            at = @At("HEAD"), cancellable = true)
    private void mcheli$hideCameraOverlays(CallbackInfo ci) {
        if (ClientEventHooks.hidesVanillaHud()) {
            ci.cancel();
        }
    }
}
