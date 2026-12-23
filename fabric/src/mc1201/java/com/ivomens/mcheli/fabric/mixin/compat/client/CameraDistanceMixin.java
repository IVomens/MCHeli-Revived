package com.ivomens.mcheli.fabric.mixin.compat.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * NeoForge's {@code CalculateDetachedCameraDistanceEvent}: the third person camera's distance before vanilla pulls it
 * in front of blocks. 1.21.1's {@code Camera.setup} passes the distance as a float, {@code getMaxZoom(4.0F)}; 1.20.1's
 * as a double, {@code getMaxZoom(4.0D)}, which is taken here as the Forge 1.20.1 glue takes it
 * ({@code forge.mixin.client.CameraMixin}). This is the 1.20.1 half.
 */
@Mixin(Camera.class)
abstract class CameraDistanceMixin {

    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"))
    private double mcheli$detachedDistance(double distance) {
        return ClientEventHooks.adjustCameraDistance((float) distance);
    }
}
