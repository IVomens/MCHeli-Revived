package com.ivomens.mcheli.fabric.mixin.compat.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * NeoForge's {@code CalculateDetachedCameraDistanceEvent}: the third person camera's distance before vanilla pulls it
 * in front of blocks. 1.21.1's {@code Camera.setup} passes the distance as a float, {@code getMaxZoom(4.0F)}; 1.20.1's
 * as a double, {@code getMaxZoom(4.0D)}. This is the 1.21.1 half.
 */
@Mixin(Camera.class)
abstract class CameraDistanceMixin {

    @ModifyExpressionValue(method = "setup", at = @At(value = "CONSTANT", args = "floatValue=4.0"))
    private float mcheli$detachedDistance(float distance) {
        return ClientEventHooks.adjustCameraDistance(distance);
    }
}
