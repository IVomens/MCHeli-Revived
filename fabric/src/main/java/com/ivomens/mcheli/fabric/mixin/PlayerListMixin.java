package com.ivomens.mcheli.fabric.mixin;

import com.ivomens.mcheli.setup.CommonEventHooks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.players.PlayerList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * A player leaves the server here, where NeoForge fires its logged-out event and Fabric API fires its
 * {@code ServerPlayerEvents.LEAVE} on the versions that have it (1.20.1's Fabric API has none).
 */
@Mixin(PlayerList.class)
abstract class PlayerListMixin {

    @Inject(method = "remove", at = @At("HEAD"))
    private void mcheli$playerLogout(ServerPlayer player, CallbackInfo ci) {
        CommonEventHooks.onPlayerLogout(player);
    }
}
