package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.ChunkTickets;
import com.ivomens.mcheli.util.Ids;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.common.world.ForgeChunkManager;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.UUID;

/**
 * Forced chunks through {@link ForgeChunkManager}. NeoForge 1.21.1 has a ticket controller per ticket set; Forge
 * 1.20.1 keeps every ticket of a mod under its mod id, with one validation callback per mod. So each set mixes
 * its own id into the owner's UUID: two sets forcing the same chunk for the same owner hold two tickets, and
 * releasing one leaves the other, as with two NeoForge controllers.
 * <p>
 * The callback, set up by {@link McheliForge}, drops every ticket saved by a previous session: our users rebuild
 * their tickets at run time (see {@link ChunkTickets}).
 */
public class ForgeChunkTickets implements ChunkTickets {

    @Override
    public TicketSet create(ResourceLocation id) {
        return new Keyed(UUID.nameUUIDFromBytes(id.toString().getBytes(StandardCharsets.UTF_8)));
    }

    /** Ticket validation callback: tickets saved by a previous session are never reinstated. */
    static void registerValidationCallback() {
        ForgeChunkManager.setForcedChunkLoadingCallback(Ids.MOD_ID, (level, helper) -> {
            for (UUID owner : new ArrayList<>(helper.getEntityTickets().keySet())) {
                helper.removeAllTickets(owner);
            }
            for (BlockPos owner : new ArrayList<>(helper.getBlockTickets().keySet())) {
                helper.removeAllTickets(owner);
            }
        });
    }

    /** The tickets of one set: the owners' UUIDs mixed with the set's own. */
    private record Keyed(UUID set) implements TicketSet {

        @Override
        public void force(ServerLevel level, UUID owner, int chunkX, int chunkZ, boolean ticking) {
            ForgeChunkManager.forceChunk(level, Ids.MOD_ID, ownerIn(owner), chunkX, chunkZ, true, ticking);
        }

        @Override
        public void release(ServerLevel level, UUID owner, int chunkX, int chunkZ, boolean ticking) {
            ForgeChunkManager.forceChunk(level, Ids.MOD_ID, ownerIn(owner), chunkX, chunkZ, false, ticking);
        }

        private UUID ownerIn(UUID owner) {
            return new UUID(owner.getMostSignificantBits() ^ this.set.getMostSignificantBits(),
                    owner.getLeastSignificantBits() ^ this.set.getLeastSignificantBits());
        }
    }
}
