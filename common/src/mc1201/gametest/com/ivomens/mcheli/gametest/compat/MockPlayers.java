package com.ivomens.mcheli.gametest.compat;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ServerboundClientInformationPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.ChatVisiblity;

import javax.annotation.Nullable;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.UUID;

/**
 * Players without a client for the game tests and benchmarks; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.8).
 * A player is made from a {@code ClientInformation} and joins with a {@code CommonListenerCookie} on 1.21.1; on
 * 1.20.1 it is made from its profile alone and its client options arrive as a {@code ServerboundClientInformationPacket}.
 * A connection sends with a flush flag on 1.21.1 and without on 1.20.1, and chunks go out in batches the client
 * acknowledges only on 1.20.2 and later.
 * <p>
 * During a tick, 1.21.1 holds back what is sent to a player and flushes it at the tick's end (and sends a new
 * player's chunks, with the entities in them, at the tick's end as well); 1.20.1 sends at once. The game tests
 * compare clients' copies tick by tick, so the 1.20.1 connection holds back each tick's packets until the tick has
 * ended, as 1.21.1's server does.
 * <p>
 * 1.20.1 has no per-player view distance: the server's applies to every player, whatever the client asks for. The
 * players of {@link #joinObserver} get the one they ask for all the same, through the game test mixins
 * ({@link PlayerViewDistance}).
 */
public final class MockPlayers {

    private MockPlayers() {
    }

    /**
     * {@code GameTestHelper.makeMockServerPlayerInLevel}, as 1.21.1's, whose connection is in a channel (1.20.1's vanilla one has none, which code that looks at
     * the connection's channel, such as Forge's networking, does not expect of a joined player): a creative player without a client.
     */
    public static ServerPlayer mockServerPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new Joined(level, new GameProfile(UUID.randomUUID(), "test-mock-player"), true);
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player);
        return player;
    }

    /**
     * A joined player named by {@code profile}, never a spectator, with vanilla's default client options, like
     * {@code GameTestHelper.makeMockServerPlayerInLevel} but with its own name.
     */
    public static ServerPlayer joinNamed(ServerLevel level, GameProfile profile) {
        ServerPlayer player = new Joined(level, profile, false);
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player);
        return player;
    }

    /**
     * A creative player joined on {@code connection} (already in a channel), whose client asks for
     * {@code viewDistance} chunks.
     */
    public static ServerPlayer joinObserver(ServerLevel level, GameProfile profile, int viewDistance,
                                            Connection connection) {
        ServerPlayer player = new Observer(level, profile, viewDistance);
        level.getServer().getPlayerList().placeNewPlayer(connection, player);
        player.updateOptions(new ServerboundClientInformationPacket("en_us", viewDistance, ChatVisiblity.FULL, true,
                0x7F, HumanoidArm.RIGHT, false, false));
        return player;
    }

    /** A creative player whose client asks for {@code viewDistance} chunks, which it gets ({@link PlayerViewDistance}). */
    /**
     * A joined player that is never a spectator, and creative if asked. A named class rather than an anonymous one:
     * javac 17 rejects an anonymous subclass of 1.20.1's ServerPlayer, whose constructor's parameters share a name in
     * the compiled game.
     */
    private static final class Joined extends ServerPlayer {

        private final boolean creative;

        Joined(ServerLevel level, GameProfile profile, boolean creative) {
            super(level.getServer(), level, profile);
            this.creative = creative;
        }

        @Override
        public boolean isSpectator() {
            return false;
        }

        @Override
        public boolean isCreative() {
            return this.creative || super.isCreative();
        }
    }

    private static final class Observer extends ServerPlayer implements PlayerViewDistance {

        private final int viewDistance;

        Observer(ServerLevel level, GameProfile profile, int viewDistance) {
            super(level.getServer(), level, profile);
            this.viewDistance = viewDistance;
        }

        @Override
        public int requestedViewDistance() {
            return this.viewDistance;
        }

        @Override
        public boolean isSpectator() {
            return false;
        }

        @Override
        public boolean isCreative() {
            return true;
        }
    }

    /**
     * A serverbound connection whose sending holds {@code lock}, so other threads can send through it too. It holds
     * back what is sent during a server tick until the tick has ended ({@link #flushEndedTicks}), as 1.21.1's server
     * does.
     */
    public static Connection lockedConnection(Object lock, MinecraftServer server) {
        return new TickFlushedConnection(lock, server);
    }

    /**
     * Lets through what a {@link #lockedConnection} holds back from ticks that have ended; call it with the lock
     * held, before reading the channel.
     */
    public static void flushEndedTicks(Connection connection) {
        if (connection instanceof TickFlushedConnection held) {
            held.flushEndedTicks();
        }
    }

    /** Chunks are not sent in acknowledged batches on 1.20.1: nothing to do. */
    public static void acknowledgeChunks(ServerPlayer player) {
        // 1.20.1 sends every chunk as soon as it is ready
    }

    /** A packet held back, with the server tick it was sent in. */
    private record Held(int tick, Packet<?> packet, @Nullable PacketSendListener listener) {
    }

    /** Holds back each tick's packets until the server has started the next tick. */
    private static final class TickFlushedConnection extends Connection {

        private final Object lock;
        private final MinecraftServer server;
        private final Deque<Held> held = new ArrayDeque<>();

        TickFlushedConnection(Object lock, MinecraftServer server) {
            super(PacketFlow.SERVERBOUND);
            this.lock = lock;
            this.server = server;
        }

        @Override
        public void send(Packet<?> packet, @Nullable PacketSendListener listener) {
            synchronized (this.lock) {
                flushEndedTicks();
                this.held.add(new Held(this.server.getTickCount(), packet, listener));
            }
        }

        void flushEndedTicks() {
            // the tick count goes up as a tick starts, so a packet of an earlier count was sent in a tick that ended
            int now = this.server.getTickCount();
            while (!this.held.isEmpty() && this.held.peek().tick() < now) {
                Held next = this.held.poll();
                super.send(next.packet(), next.listener());
            }
        }
    }
}
