package com.ivomens.mcheli.mixin.compat.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The GUI pass of a frame whose GUI vanilla skips. 1.21.1's {@code GameRenderer.render} calls {@code Gui.render}
 * whenever it draws the level, the GUI hidden (F1) or not, and the loaders' GUI start and end hooks run in it, so what
 * the mod draws at the GUI's end (the wingman markers, the client benchmark's and the inspector's overlays) shows with
 * F1 as well. 1.20.1 calls it only while the GUI is shown or a screen is open (Forge 1.20.1's {@code ForgeGui} as
 * well), so with F1 and no screen those hooks never ran; here they run at the place of the skipped GUI, with the same
 * {@code GuiGraphics}, in 1.21.1's order (start, end, then the overlays). The vanilla GUI itself stays hidden, as on
 * 1.21.1, where its layers draw nothing with F1. This is the 1.20.1 half; the 1.21.1 half adds nothing.
 */
@Mixin(GameRenderer.class)
abstract class MixinGameRendererGui {

    @Shadow
    @Final
    Minecraft minecraft;

    /** Right after the GUI pass, where the overlay or the screen is drawn next. */
    @Inject(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Minecraft;getOverlay()Lnet/minecraft/client/gui/screens/Overlay;", ordinal = 0))
    private void mcheli$guiPassWhileHidden(CallbackInfo ci, @Local(argsOnly = true) boolean renderLevel,
                                           @Local GuiGraphics graphics) {
        // the frames in which 1.20.1 skips Gui.render, where 1.21.1 calls it
        if (renderLevel && this.minecraft.level != null && this.minecraft.options.hideGui
                && this.minecraft.screen == null) {
            ClientEventHooks.onRenderGuiStart();
            ClientEventHooks.onRenderGuiEnd();
            ClientEventHooks.onRenderGuiOverlay(graphics);
        }
    }
}
