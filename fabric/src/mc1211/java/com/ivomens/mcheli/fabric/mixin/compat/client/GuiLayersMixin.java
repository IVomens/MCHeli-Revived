package com.ivomens.mcheli.fabric.mixin.compat.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import com.ivomens.mcheli.setup.client.HudLayers;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The HUD the way NeoForge's GUI layers draw it. MCHeli's two layers are drawn as layers of their own
 * (one layer step further back in depth) right after the vanilla camera overlays and the chat, where
 * NeoForge registers them. While riding, the camera overlays are skipped, as NeoForge hides that layer. The GUI
 * start and end hooks wrap the layers as NeoForge's {@code RenderGuiEvent} does.
 * <p>
 * 1.20.5 split the GUI into layers ({@code LayeredDraw}) with {@code renderCameraOverlays} and {@code renderChat};
 * 1.20.1's {@code Gui.render} draws everything in one method from a partial tick. This is the 1.21.1 half.
 */
@Mixin(Gui.class)
abstract class GuiLayersMixin {

    /** The depth step {@code LayeredDraw} puts between two layers. */
    @Unique
    private static final float LAYER_DEPTH = 200.0F;

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/LayeredDraw;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V"))
    private void mcheli$guiStart(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        ClientEventHooks.onRenderGuiStart();
    }

    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/LayeredDraw;render(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V",
            shift = At.Shift.AFTER))
    private void mcheli$guiEnd(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        ClientEventHooks.onRenderGuiEnd();
        ClientEventHooks.onRenderGuiOverlay(graphics);
    }

    @WrapMethod(method = "renderCameraOverlays")
    private void mcheli$cameraOverlaysThenHud(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
        if (!ClientEventHooks.hidesVanillaHud()) {
            original.call(graphics, delta);
        }
        HudLayers.renderHud(graphics, mcheli$asLayer(graphics, delta));
    }

    @WrapMethod(method = "renderChat")
    private void mcheli$chatThenHudTop(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
        original.call(graphics, delta);
        HudLayers.renderTop(graphics, mcheli$asLayer(graphics, delta));
    }

    /** Steps forward as {@code LayeredDraw} does before a layer; returns the partial tick a layer is given. */
    @Unique
    private static float mcheli$asLayer(GuiGraphics graphics, DeltaTracker delta) {
        graphics.pose().translate(0.0F, 0.0F, LAYER_DEPTH);
        return delta.getGameTimeDeltaPartialTick(true);
    }
}
