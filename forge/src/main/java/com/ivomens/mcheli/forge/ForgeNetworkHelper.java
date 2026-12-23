package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.NetworkHelper;
import com.ivomens.mcheli.platform.Payload;
import com.ivomens.mcheli.util.state.RegistryHolder;
import io.netty.buffer.Unpooled;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.game.ServerboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.event.EventNetworkChannel;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * MCHeli's payloads on Forge 1.20.1: one {@link EventNetworkChannel} per payload id, named after the id, whose
 * version is the protocol version. A payload travels in a vanilla custom payload packet with its id and the bytes
 * its spec's encoder writes, which is the layout NeoForge 1.21.1 puts on the wire (the id, then the codec's bytes),
 * and the receiver decodes it with the spec's decoder on the network thread and runs its handler on the main thread,
 * as NeoForge does. A client without MCHeli, or with another protocol version, cannot join, as on NeoForge, and a
 * connection without the channel (fake players) is skipped.
 * <p>
 * A payload sent to several players in a row (to everyone tracking an entity, for example) is encoded once: the
 * packet keeps its bytes and writes a slice of them for each connection.
 */
public class ForgeNetworkHelper implements NetworkHelper {

    /** The channel and spec of each payload id, made while the mod is constructed and read on any thread after. */
    @RegistryHolder
    private static Map<ResourceLocation, Channel<?>> channels = Map.of();

    /** The last payload each thread sent to a player, with its packet. */
    private final ThreadLocal<Encoded> lastSent = new ThreadLocal<>();

    @Override
    public void registerPayloads(String protocolVersion, List<PayloadSpec<?>> payloads) {
        Map<ResourceLocation, Channel<?>> made = new HashMap<>();
        for (PayloadSpec<?> spec : payloads) {
            made.put(spec.id(), channel(protocolVersion, spec));
        }
        channels = Map.copyOf(made);
    }

    @Override
    public void sendToServer(Payload payload) {
        PacketDistributor.SERVER.noArg().send(new ServerboundCustomPayloadPacket(payload.payloadId(), encode(payload)));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, Payload payload) {
        Channel<?> channel = channelOf(payload);
        if (player.connection != null && isPresent(channel, player.connection.connection)) {
            player.connection.send(clientbound(payload));
        }
    }

    /**
     * The players the entity's tracker sends to, in its order: what NeoForge's {@code ChunkMap.getPlayersWatching}
     * returns (its fields are opened by this module's access transformer).
     */
    @Override
    public List<ServerPlayer> getPlayersTracking(Entity entity) {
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

    @Override
    @Nullable
    public Payload payloadOf(Object packet) {
        if (packet instanceof ClientboundCustomPayloadPacket custom) {
            Channel<?> channel = channels.get(custom.getIdentifier());
            // getData() is a copy, so reading it leaves the packet as it is
            return channel == null ? null : channel.spec().decoder().apply(custom.getData());
        }
        return null;
    }

    /** The packet of a payload, encoded once for players it is sent to one after another on the same thread. */
    private Packet<?> clientbound(Payload payload) {
        Encoded last = this.lastSent.get();
        if (last != null && last.payload() == payload) {
            return last.packet();
        }
        ClientboundCustomPayloadPacket packet = new ClientboundCustomPayloadPacket(payload.payloadId(), encode(payload));
        this.lastSent.set(new Encoded(payload, packet));
        return packet;
    }

    @SuppressWarnings("unchecked")
    private static <T extends Payload> FriendlyByteBuf encode(Payload payload) {
        PayloadSpec<T> spec = (PayloadSpec<T>) channelOf(payload).spec();
        FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
        spec.encoder().accept(buf, (T) payload);
        return buf;
    }

    private static Channel<?> channelOf(Payload payload) {
        Channel<?> channel = channels.get(payload.payloadId());
        if (channel == null) {
            throw new IllegalArgumentException("Payload " + payload.payloadId() + " was never registered");
        }
        return channel;
    }

    /** Whether the other side has the channel; a connection with no network channel (a fake player's) has none. */
    private static boolean isPresent(Channel<?> channel, Connection connection) {
        return connection.channel() != null && channel.channel().isRemotePresent(connection);
    }

    private static <T extends Payload> Channel<T> channel(String protocolVersion, PayloadSpec<T> spec) {
        EventNetworkChannel channel = NetworkRegistry.newEventChannel(spec.id(), () -> protocolVersion,
                protocolVersion::equals, protocolVersion::equals);
        channel.addListener((NetworkEvent event) -> receive(spec, event));
        return new Channel<>(channel, spec);
    }

    /** On the network thread: decodes the payload there and runs its handler on the main thread. */
    private static <T extends Payload> void receive(PayloadSpec<T> spec, NetworkEvent event) {
        FriendlyByteBuf buf = event.getPayload();
        if (buf == null || !(event instanceof NetworkEvent.ServerCustomPayloadEvent
                || event instanceof NetworkEvent.ClientCustomPayloadEvent)) {
            return; // channel registration changes and login events
        }
        NetworkEvent.Context context = event.getSource().get();
        T payload = spec.decoder().apply(buf);
        if (context.getDirection() == NetworkDirection.PLAY_TO_SERVER) {
            ServerPlayer sender = context.getSender();
            if (spec.onServer() != null && sender != null) {
                context.enqueueWork(() -> spec.onServer().accept(payload, sender));
            }
        } else if (context.getDirection() == NetworkDirection.PLAY_TO_CLIENT && spec.onClient() != null) {
            context.enqueueWork(() -> spec.onClient().accept(payload));
        }
        context.setPacketHandled(true);
    }

    private record Channel<T extends Payload>(EventNetworkChannel channel, PayloadSpec<T> spec) {
    }

    private record Encoded(Payload payload, Packet<?> packet) {
    }
}
