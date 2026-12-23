package com.ivomens.mcheli.forge.mixin.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * NeoForge's {@code CalculatePlayerTurnEvent}, which Forge 1.20.1 lacks: while MCHeli turns the player, the mouse
 * does not (the sensitivity becomes zero and the cinematic camera is off), as the NeoForge module sets it.
 */
@Mixin(MouseHandler.class)
abstract class MouseHandlerMixin {

    /** Makes vanilla's {@code 0.6 * s + 0.2} sensitivity zero. */
    @Unique
    private static final double NO_SENSITIVITY = -1.0 / 3.0;

    @ModifyExpressionValue(method = "turnPlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/OptionInstance;get()Ljava/lang/Object;", ordinal = 0))
    private Object mcheli$sensitivity(Object sensitivity) {
        return ClientEventHooks.isControllingPlayerTurn() ? NO_SENSITIVITY : sensitivity;
    }

    @ModifyExpressionValue(method = "turnPlayer", at = @At(value = "FIELD",
            target = "Lnet/minecraft/client/Options;smoothCamera:Z"))
    private boolean mcheli$cinematicCamera(boolean smoothCamera) {
        return smoothCamera && !ClientEventHooks.isControllingPlayerTurn();
    }
}
