package com.ivomens.mcheli.gametest.compat.mixin;

import com.ivomens.mcheli.gametest.compat.PlayerViewDistance;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The chunks a game test player is sent, within its own view distance as on 1.20.2 and later
 * ({@link PlayerViewDistance}); game tests only, never in the mod's jar. 1.20.1's {@code ChunkMap} reads the server's
 * view distance where 1.21.1's asks {@code getPlayerViewDistance(player)}: when a player joins or leaves
 * ({@code updatePlayerStatus}), when it moves to another chunk ({@code move}) and when the players a chunk's packets go
 * to are picked ({@code getPlayers}). Each read here is the player's own. A change of the server's view distance
 * ({@code setViewDistance}) only touches what {@code getPlayers} returns, so it keeps a player's own as well.
 * <p>
 * The game test mixins run in development runs only, where the game has Mojang names, so they are not remapped
 * ({@code remap = false}: no refmap, and no mappings for the annotation processor to check them against).
 */
@Mixin(value = ChunkMap.class, remap = false)
abstract class ChunkMapViewMixin {

    @ModifyExpressionValue(method = {"updatePlayerStatus", "move"},
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ChunkMap;viewDistance:I"))
    private int mcheli$movingPlayerView(int serverViewDistance, @Local(argsOnly = true) ServerPlayer player) {
        return PlayerViewDistance.of(player, serverViewDistance);
    }

    @ModifyExpressionValue(method = "getPlayers",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ChunkMap;viewDistance:I"))
    private int mcheli$watchingPlayerView(int serverViewDistance, @Local ServerPlayer player) {
        return PlayerViewDistance.of(player, serverViewDistance);
    }
}
