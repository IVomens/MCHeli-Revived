package com.ivomens.mcheli.gametest.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

/**
 * A game test player whose client asks for a view distance of its own; this is the 1.21.1 half
 * (docs/PORT_1_20_1.md §5.8). Every 1.21.1 player has the view distance its client asks for, within the server's
 * ({@code ChunkMap.getPlayerViewDistance}, the same sum as {@link #of}), so nothing here is needed. 1.20.1 has the
 * server's view distance alone, and its half gives the players of {@code MockPlayers.joinObserver} theirs.
 */
public interface PlayerViewDistance {

    /** The view distance the player's client asked for, in chunks. */
    int requestedViewDistance();

    /** The view distance the server uses for {@code player}: what it asked for, within the server's. */
    static int of(ServerPlayer player, int serverViewDistance) {
        return Mth.clamp(player.requestedViewDistance(), 2, serverViewDistance);
    }
}
