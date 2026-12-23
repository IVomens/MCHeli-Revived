package com.ivomens.mcheli.gametest.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;

/**
 * A game test player whose client asks for a view distance of its own; this is the 1.20.1 half
 * (docs/PORT_1_20_1.md §5.8). 1.20.2 gave every player the view distance its client asks for, within the server's
 * (vanilla's {@code ChunkMap.getPlayerViewDistance}): the chunks the player is sent and the entities it is sent are
 * that close. 1.20.1 has the server's view distance alone, so the players of {@link MockPlayers#joinObserver} (the
 * benchmark's crew and observer, the network sync tests' players) say what they asked for here, and the game test
 * mixins ({@code gametest.compat.mixin}, never in the mod's jar) give them 1.21.1's view distance, chunks and
 * entity tracking. Other players keep the server's.
 */
public interface PlayerViewDistance {

    /** The view distance the player's client asked for, in chunks. */
    int requestedViewDistance();

    /** The view distance the server uses for {@code player}: what it asked for, within the server's. */
    static int of(ServerPlayer player, int serverViewDistance) {
        return player instanceof PlayerViewDistance view
                ? Mth.clamp(view.requestedViewDistance(), 2, serverViewDistance)
                : serverViewDistance;
    }
}
