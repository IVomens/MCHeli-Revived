package com.ivomens.mcheli.fabric.mixin.client;

import com.ivomens.mcheli.fabric.event.McheliEvents;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Entities join a client level here; NeoForge fires its join event first. The entity is taken by type from the
 * arguments, which are {@code (Entity)} on 1.21.1 and {@code (int, Entity)} on 1.20.1.
 */
@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {

    @Inject(method = "addEntity", at = @At("HEAD"))
    private void mcheli$entityJoin(CallbackInfo ci, @Local(argsOnly = true) Entity entity) {
        McheliEvents.ENTITY_JOIN.invoker().onLevelChange(entity, (ClientLevel) (Object) this);
    }
}
