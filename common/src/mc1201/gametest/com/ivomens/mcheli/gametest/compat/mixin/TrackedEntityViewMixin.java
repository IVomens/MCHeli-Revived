package com.ivomens.mcheli.gametest.compat.mixin;

import com.ivomens.mcheli.gametest.compat.PlayerViewDistance;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ChunkPos;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The entities a game test player is sent, as on 1.20.2 and later ({@link PlayerViewDistance}); game tests only,
 * never in the mod's jar. 1.21.1's {@code TrackedEntity.updatePlayer} caps an entity's tracking range at the
 * player's view distance and sends the entity only while its chunk is one the player has
 * ({@code ChunkMap.isChunkTracked}); 1.20.1's caps it at the server's and has no chunk check. For a player with a
 * view distance of its own both are 1.21.1's here: the chunks are those around the chunk the player is in, which
 * 1.21.1's {@code ChunkMap.tick} centres the player's chunk view on every tick (1.20.1 moves a player's chunks only
 * in {@code ChunkMap.move}, which a player without a client riding a vehicle never reaches), and 1.20.1 sends a
 * chunk at once, so none is still pending.
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity", remap = false)
abstract class TrackedEntityViewMixin {

    @Shadow
    @Final
    Entity entity;

    @ModifyExpressionValue(method = "updatePlayer",
            at = @At(value = "FIELD", target = "Lnet/minecraft/server/level/ChunkMap;viewDistance:I"))
    private int mcheli$playerView(int serverViewDistance, @Local(argsOnly = true) ServerPlayer player) {
        return PlayerViewDistance.of(player, serverViewDistance);
    }

    @ModifyExpressionValue(method = "updatePlayer", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;broadcastToPlayer(Lnet/minecraft/server/level/ServerPlayer;)Z"))
    private boolean mcheli$inPlayersChunks(boolean broadcast, @Local(argsOnly = true) ServerPlayer player) {
        if (!broadcast || !(player instanceof PlayerViewDistance)) {
            return broadcast;
        }
        ChunkPos center = player.chunkPosition();
        int viewDistance = PlayerViewDistance.of(player,
                ((ChunkMapAccess) player.serverLevel().getChunkSource().chunkMap).mcheli$serverViewDistance());
        return ChunkMap.isChunkInRange(this.entity.chunkPosition().x, this.entity.chunkPosition().z, center.x,
                center.z, viewDistance);
    }
}
