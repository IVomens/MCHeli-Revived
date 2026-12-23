package com.ivomens.mcheli.gametest.compat;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

import javax.annotation.Nullable;

/**
 * Players without a client for the game tests and benchmarks; this is the 1.21.1 half (docs/PORT_1_20_1.md §5.8).
 * A player is made from a {@code ClientInformation} and joins with a {@code CommonListenerCookie} on 1.21.1; on
 * 1.20.1 it is made from its profile alone and its client options arrive as a {@code ServerboundClientInformationPacket}.
 * A connection sends with a flush flag on 1.21.1 and without on 1.20.1, and chunks go out in batches the client
 * acknowledges only on 1.20.2 and later.
 * <p>
 * During a tick, 1.21.1 holds back what is sent to a player and flushes it at the tick's end (and sends a new
 * player's chunks, with the entities in them, at the tick's end as well); 1.20.1 sends at once. The game tests
 * compare clients' copies tick by tick, so the 1.20.1 connection holds back each tick's packets until the tick has
 * ended, as 1.21.1's server does.
 */
public final class MockPlayers {

    private MockPlayers() {
    }

    /**
     * {@code GameTestHelper.makeMockServerPlayerInLevel}, as vanilla's own: a creative player without a client.
     */
    public static ServerPlayer mockServerPlayer(GameTestHelper helper) {
        return helper.makeMockServerPlayerInLevel();
    }

    /**
     * A joined player named by {@code profile}, never a spectator, with vanilla's default client options, like
     * {@code GameTestHelper.makeMockServerPlayerInLevel} but with its own name.
     */
    public static ServerPlayer joinNamed(ServerLevel level, GameProfile profile) {
        CommonListenerCookie cookie = CommonListenerCookie.createInitial(profile, false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, cookie.gameProfile(),
                cookie.clientInformation()) {
            @Override
            public boolean isSpectator() {
                return false;
            }
        };
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player, cookie);
        return player;
    }

    /**
     * A creative player joined on {@code connection} (already in a channel), whose client asks for
     * {@code viewDistance} chunks.
     */
    public static ServerPlayer joinObserver(ServerLevel level, GameProfile profile, int viewDistance,
                                            Connection connection) {
        ClientInformation client = new ClientInformation("en_us", viewDistance, ChatVisiblity.FULL, true, 0x7F,
                HumanoidArm.RIGHT, false, false);
        ServerPlayer player = new ServerPlayer(level.getServer(), level, profile, client) {
            @Override
            public boolean isSpectator() {
                return false;
            }

            @Override
            public boolean isCreative() {
                return true;
            }
        };
        level.getServer().getPlayerList().placeNewPlayer(connection, player,
                new CommonListenerCookie(profile, 0, client, false));
        player.updateOptions(client);
        return player;
    }

    /**
     * A serverbound connection whose sending holds {@code lock}, so other threads can send through it too. On 1.21.1
     * the server itself holds a player's packets back during a tick and flushes them at its end.
     */
    public static Connection lockedConnection(Object lock, MinecraftServer server) {
        return new Connection(PacketFlow.SERVERBOUND) {
            @Override
            public void send(Packet<?> packet, @Nullable PacketSendListener listener, boolean flush) {
                synchronized (lock) {
                    super.send(packet, listener, flush);
                }
            }
        };
    }

    /**
     * Lets through what a {@link #lockedConnection} holds back from ticks that have ended; call it with the lock
     * held, before reading the channel. Nothing to do on 1.21.1, whose server flushes at the end of each tick.
     */
    public static void flushEndedTicks(Connection connection) {
        // the server suspends flushing during its tick (ServerCommonPacketListenerImpl.suspendFlushing)
    }

    /** Tells the server the client took its last chunk batch, as a real client does, so chunks keep coming. */
    public static void acknowledgeChunks(ServerPlayer player) {
        player.connection.chunkSender.onChunkBatchReceivedByClient(64.0F);
    }
}
