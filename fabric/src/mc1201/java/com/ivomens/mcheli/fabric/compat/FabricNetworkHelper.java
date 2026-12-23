package com.ivomens.mcheli.fabric.compat;

import com.ivomens.mcheli.fabric.TrackingPlayers;
import com.ivomens.mcheli.platform.NetworkHelper;
import com.ivomens.mcheli.platform.Payload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundCustomPayloadPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Executor;

/**
 * Payloads through Fabric's networking API. The server receivers are registered during common init; the client
 * receivers wait for {@link #registerClientReceivers}, which the client initializer calls with the client thread, so
 * a dedicated server never loads the client networking classes and this class touches no client class.
 * <p>
 * Fabric negotiates channels, not versions, so the protocol version is not checked; both sides run the
 * same jar. A client without MCHeli's channels gets no MCHeli payloads, as on NeoForge.
 * <p>
 * The version seam of the Fabric glue's networking: Fabric on 1.20.1 has one channel per payload id, and a custom
 * payload packet carries the id and a raw buffer, which the spec's encoder writes and its decoder reads: the bytes
 * after the id are those 1.21.1's payload types write. Fabric hands 1.20.1's channel handlers the buffer on the
 * network thread, so the payload is decoded there and handled on the main thread of the receiving side, as 1.21.1's
 * Fabric does. This is the 1.20.1 half.
 */
public class FabricNetworkHelper implements NetworkHelper {

    private final List<PayloadSpec<?>> clientbound = new ArrayList<>();
    /** The spec of each payload id; written while the mod is constructed, read-only afterwards. */
    private volatile Map<ResourceLocation, PayloadSpec<?>> specs = Map.of();

    @Override
    public synchronized void registerPayloads(String protocolVersion, List<PayloadSpec<?>> payloads) {
        Map<ResourceLocation, PayloadSpec<?>> specs = new HashMap<>(this.specs);
        for (PayloadSpec<?> spec : payloads) {
            specs.put(spec.id(), spec);
            if (spec.onServer() != null) {
                registerServerbound(spec);
            } else {
                this.clientbound.add(spec);
            }
        }
        this.specs = Map.copyOf(specs);
    }

    private static <T extends Payload> void registerServerbound(PayloadSpec<T> spec) {
        ServerPlayNetworking.registerGlobalReceiver(spec.id(), (server, player, handler, buf, sender) -> {
            T payload = spec.decoder().apply(buf);
            server.execute(() -> spec.onServer().accept(payload, player));
        });
    }

    /**
     * Called by the client initializer; client handlers run on {@code clientThread}, the client's main thread: Fabric
     * on 1.20.1 calls the receivers on the network thread, so each payload is decoded there and handed over.
     */
    public synchronized void registerClientReceivers(Executor clientThread) {
        for (PayloadSpec<?> spec : this.clientbound) {
            registerClientbound(spec, clientThread);
        }
    }

    private static <T extends Payload> void registerClientbound(PayloadSpec<T> spec, Executor clientThread) {
        ClientPlayNetworking.registerGlobalReceiver(spec.id(), (client, handler, buf, sender) -> {
            T payload = spec.decoder().apply(buf);
            clientThread.execute(() -> spec.onClient().accept(payload));
        });
    }

    @Override
    public void sendToServer(Payload payload) {
        ClientPlayNetworking.send(payload.payloadId(), encode(payload));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, Payload payload) {
        PayloadSpec<?> spec = specOf(payload.payloadId());
        if (player.connection != null && ServerPlayNetworking.canSend(player, spec.id())) {
            ServerPlayNetworking.send(player, spec.id(), encode(payload));
        }
    }

    @Override
    @Nullable
    public Payload payloadOf(Object packet) {
        if (packet instanceof ClientboundCustomPayloadPacket custom) {
            PayloadSpec<?> spec = this.specs.get(custom.getIdentifier());
            // getData() is a copy, so the packet's own buffer is not read
            return spec != null ? spec.decoder().apply(custom.getData()) : null;
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private <T extends Payload> FriendlyByteBuf encode(Payload payload) {
        PayloadSpec<T> spec = (PayloadSpec<T>) specOf(payload.payloadId());
        FriendlyByteBuf buf = PacketByteBufs.create();
        spec.encoder().accept(buf, (T) payload);
        return buf;
    }

    private PayloadSpec<?> specOf(ResourceLocation id) {
        PayloadSpec<?> spec = this.specs.get(id);
        if (spec == null) {
            throw new IllegalArgumentException("Payload " + id + " was never registered");
        }
        return spec;
    }

    @Override
    public List<ServerPlayer> getPlayersTracking(Entity entity) {
        return TrackingPlayers.of(entity);
    }
}
