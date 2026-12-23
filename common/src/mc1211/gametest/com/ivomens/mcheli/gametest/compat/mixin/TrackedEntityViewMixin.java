package com.ivomens.mcheli.gametest.compat.mixin;

import org.spongepowered.asm.mixin.Mixin;

/**
 * The entities a game test player is sent, within its own view distance and chunks
 * ({@code gametest.compat.PlayerViewDistance}). 1.21.1's {@code TrackedEntity.updatePlayer} does so for every player
 * already, so there is nothing to change; this is the 1.21.1 half, which is not applied (1.21.1's game test mixin
 * config lists none).
 */
@Mixin(targets = "net.minecraft.server.level.ChunkMap$TrackedEntity")
abstract class TrackedEntityViewMixin {
}
