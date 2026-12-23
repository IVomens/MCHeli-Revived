package com.ivomens.mcheli.gametest.compat.mixin;

import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;

/**
 * The chunks a game test player is sent, within its own view distance ({@code gametest.compat.PlayerViewDistance}).
 * 1.21.1's {@code ChunkMap} asks every player's own already ({@code getPlayerViewDistance}), so there is nothing to
 * change; this is the 1.21.1 half, which is not applied (1.21.1's game test mixin config lists none).
 */
@Mixin(ChunkMap.class)
abstract class ChunkMapViewMixin {
}
