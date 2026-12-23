package com.ivomens.mcheli.example.gametest.forge;

import com.ivomens.mcheli.example.gametest.ExampleTestPlatform;
import com.mojang.authlib.GameProfile;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.ModList;

import java.nio.file.Path;
import java.util.UUID;

/** {@link ExampleTestPlatform} on Forge 1.20.1 (and NeoForge's 1.20.1 fork). */
public final class ForgeTestPlatform implements ExampleTestPlatform {

    @Override
    public Path modFile(String modId) {
        return ModList.get().getModFileById(modId).getFile().getFilePath();
    }

    /**
     * Vanilla 1.20.1's {@code makeMockServerPlayerInLevel} joins its player with a connection outside any channel,
     * which Forge's networking does not expect of a joined player; this is that method with the connection in a
     * channel, as 1.21.1's has it (and as MCHeli's own game tests make their players on 1.20.1).
     */
    @Override
    public ServerPlayer mockPlayer(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = new MockPlayer(level, new GameProfile(UUID.randomUUID(), "test-mock-player"));
        Connection connection = new Connection(PacketFlow.SERVERBOUND);
        new EmbeddedChannel(connection);
        level.getServer().getPlayerList().placeNewPlayer(connection, player);
        return player;
    }

    /**
     * A creative player that is never a spectator. A named class rather than an anonymous one: javac 17 rejects an
     * anonymous subclass of 1.20.1's ServerPlayer, whose constructor's parameters share a name in the compiled game.
     */
    private static final class MockPlayer extends ServerPlayer {

        MockPlayer(ServerLevel level, GameProfile profile) {
            super(level.getServer(), level, profile);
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
}
