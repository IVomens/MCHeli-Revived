package com.ivomens.mcheli.gametest.compat;

import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketSendListener;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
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
 */
public final class MockPlayers {

    private MockPlayers() {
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

    /** A serverbound connection whose sending holds {@code lock}, so other threads can send through it too. */
    public static Connection lockedConnection(Object lock) {
        return new Connection(PacketFlow.SERVERBOUND) {
            @Override
            public void send(Packet<?> packet, @Nullable PacketSendListener listener, boolean flush) {
                synchronized (lock) {
                    super.send(packet, listener, flush);
                }
            }
        };
    }

    /** Tells the server the client took its last chunk batch, as a real client does, so chunks keep coming. */
    public static void acknowledgeChunks(ServerPlayer player) {
        player.connection.chunkSender.onChunkBatchReceivedByClient(64.0F);
    }
}
