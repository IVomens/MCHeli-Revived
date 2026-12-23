package com.ivomens.mcheli.fabric;

import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** The players tracking an entity, read from the entity tracker: {@code NetworkHelper.getPlayersTracking}. */
public final class TrackingPlayers {

    private TrackingPlayers() {
    }

    /** The same players, in the same order, as NeoForge's {@code ChunkMap.getPlayersWatching}. */
    public static List<ServerPlayer> of(Entity entity) {
        if (!(entity.level() instanceof ServerLevel level)) {
            return List.of();
        }
        ChunkMap.TrackedEntity tracked = level.getChunkSource().chunkMap.entityMap.get(entity.getId());
        if (tracked == null) {
            return List.of();
        }
        List<ServerPlayer> players = new ArrayList<>(tracked.seenBy.size());
        for (ServerPlayerConnection connection : tracked.seenBy) {
            players.add(connection.getPlayer());
        }
        return Collections.unmodifiableList(players);
    }
}
