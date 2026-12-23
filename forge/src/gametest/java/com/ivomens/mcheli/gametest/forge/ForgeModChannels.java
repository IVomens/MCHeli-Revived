package com.ivomens.mcheli.gametest.forge;

import com.ivomens.mcheli.gametest.bench.ModChannels;
import io.netty.buffer.Unpooled;
import io.netty.util.Attribute;
import io.netty.util.AttributeKey;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.MCRegisterPacketHandler;
import net.minecraftforge.network.NetworkEvent;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Registers the channels for the connection as a client's {@code minecraft:register} packet would, which Forge checks
 * ({@code isRemotePresent}) before MCHeli sends on them.
 */
public class ForgeModChannels implements ModChannels {

    /** Forge's attribute for the channels the other side registered ({@code NetworkConstants.FML_MC_REGISTRY}). */
    private static final AttributeKey<MCRegisterPacketHandler.ChannelList> REGISTERED =
            AttributeKey.valueOf("minecraft:netregistry");

    @Override
    public void open(ServerPlayer player, Connection connection, Collection<ResourceLocation> payloadIds) {
        Attribute<MCRegisterPacketHandler.ChannelList> attribute = connection.channel().attr(REGISTERED);
        attribute.setIfAbsent(new MCRegisterPacketHandler.ChannelList());
        MCRegisterPacketHandler.ChannelList channels = attribute.get();
        Set<ResourceLocation> ids = new LinkedHashSet<>(channels.getRemoteLocations());
        ids.addAll(payloadIds);
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        for (ResourceLocation id : ids) {
            buf.writeBytes(id.toString().getBytes(StandardCharsets.UTF_8));
            buf.writeByte(0);
        }
        // The registration change event it posts to each channel has no payload, which MCHeli's channels ignore.
        channels.updateFrom(() -> null, buf, NetworkEvent.RegistrationChangeType.REGISTER);
    }
}
