package com.ivomens.mcheli.fabric;

import com.ivomens.mcheli.platform.NetworkHelper;
import com.ivomens.mcheli.platform.Payload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerPlayerConnection;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Payloads through Fabric's networking API. Both directions' payload types and the server receivers
 * are registered during common init; the client receivers wait for {@link #registerClientReceivers},
 * which the client initializer calls, so a dedicated server never loads the client networking classes.
 * <p>
 * Fabric negotiates channels, not versions, so the protocol version is not checked; both sides run the
 * same jar. A client without MCHeli's channels gets no MCHeli payloads, as on NeoForge.
 * <p>
 * Written against Fabric API's 1.20.5+ payload API ({@link WirePayload}); Fabric on 1.20.1 has a channel per id
 * with a raw buffer instead, so this class becomes a version seam of the Fabric overlays with the 1.20.1 port.
 */
public class FabricNetworkHelper implements NetworkHelper {

    private final List<PayloadSpec<?>> clientbound = new ArrayList<>();
    /** The vanilla payload type of each payload id; written while the mod is constructed, read-only afterwards. */
    private volatile Map<ResourceLocation, CustomPacketPayload.Type<WirePayload>> types = Map.of();

    @Override
    public synchronized void registerPayloads(String protocolVersion, List<PayloadSpec<?>> payloads) {
        Map<ResourceLocation, CustomPacketPayload.Type<WirePayload>> types = new HashMap<>(this.types);
        for (PayloadSpec<?> spec : payloads) {
            CustomPacketPayload.Type<WirePayload> type = new CustomPacketPayload.Type<>(spec.id());
            types.put(spec.id(), type);
            if (spec.onServer() != null) {
                registerServerbound(type, spec);
            } else {
                PayloadTypeRegistry.playS2C().register(type, WirePayload.codec(type, spec));
                this.clientbound.add(spec);
            }
        }
        this.types = Map.copyOf(types);
    }

    @SuppressWarnings("unchecked")
    private static <T extends Payload> void registerServerbound(CustomPacketPayload.Type<WirePayload> type,
                                                                PayloadSpec<T> spec) {
        PayloadTypeRegistry.playC2S().register(type, WirePayload.codec(type, spec));
        // Fabric runs play payload handlers on the server thread.
        ServerPlayNetworking.registerGlobalReceiver(type,
                (wire, context) -> spec.onServer().accept((T) wire.payload(), context.player()));
    }

    /** Called by the client initializer; client handlers run on the client thread. */
    public synchronized void registerClientReceivers() {
        for (PayloadSpec<?> spec : this.clientbound) {
            registerClientbound(this.types.get(spec.id()), spec);
        }
    }

    @SuppressWarnings("unchecked")
    private static <T extends Payload> void registerClientbound(CustomPacketPayload.Type<WirePayload> type,
                                                                PayloadSpec<T> spec) {
        ClientPlayNetworking.registerGlobalReceiver(type, (wire, context) -> spec.onClient().accept((T) wire.payload()));
    }

    @Override
    public void sendToServer(Payload payload) {
        ClientPlayNetworking.send(new WirePayload(typeOf(payload), payload));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, Payload payload) {
        CustomPacketPayload.Type<WirePayload> type = typeOf(payload);
        if (player.connection != null && ServerPlayNetworking.canSend(player, type)) {
            ServerPlayNetworking.send(player, new WirePayload(type, payload));
        }
    }

    @Override
    @Nullable
    public Payload payloadOf(Object packet) {
        return packet instanceof ClientboundCustomPayloadPacket custom && custom.payload() instanceof WirePayload wire
                ? wire.payload()
                : null;
    }

    private CustomPacketPayload.Type<WirePayload> typeOf(Payload payload) {
        CustomPacketPayload.Type<WirePayload> type = this.types.get(payload.payloadId());
        if (type == null) {
            throw new IllegalArgumentException("Payload " + payload.payloadId() + " was never registered");
        }
        return type;
    }

    /** The same players, in the same order, as NeoForge's {@code ChunkMap.getPlayersWatching}. */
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
}
