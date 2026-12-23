package com.ivomens.mcheli.forge.mixin.client;

import com.ivomens.mcheli.setup.client.ClientEventHooks;
import net.minecraft.client.Camera;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * NeoForge's {@code CalculateDetachedCameraDistanceEvent}, which Forge 1.20.1 lacks: the distance the detached
 * camera backs away from the player before it is cut short by blocks (vanilla 4 blocks). The camera's roll comes
 * from Forge's own {@code ViewportEvent.ComputeCameraAngles}, as on NeoForge.
 */
@Mixin(Camera.class)
abstract class CameraMixin {

    @ModifyArg(method = "setup", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"))
    private double mcheli$detachedDistance(double distance) {
        return ClientEventHooks.adjustCameraDistance((float) distance);
    }
}
