package com.ivomens.mcheli.neoforge;

import com.ivomens.mcheli.platform.NetworkHelper;
import com.ivomens.mcheli.platform.Payload;
import com.ivomens.mcheli.util.state.RegistryHolder;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.handling.IPayloadHandler;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NeoForgeNetworkHelper implements NetworkHelper {

    /** Handed over by the common setup during mod construction, read when the payload event fires. */
    @RegistryHolder
    private static String protocolVersion;
    @RegistryHolder
    private static List<PayloadSpec<?>> payloads = List.of();
    /** The vanilla payload type of each payload id, built with {@link #payloads}. */
    @RegistryHolder
    private static Map<ResourceLocation, CustomPacketPayload.Type<WirePayload>> types = Map.of();

    @Override
    public void registerPayloads(String protocolVersion, List<PayloadSpec<?>> payloads) {
        Map<ResourceLocation, CustomPacketPayload.Type<WirePayload>> types = new HashMap<>();
        for (PayloadSpec<?> spec : payloads) {
            types.put(spec.id(), new CustomPacketPayload.Type<>(spec.id()));
        }
        NeoForgeNetworkHelper.protocolVersion = protocolVersion;
        NeoForgeNetworkHelper.payloads = List.copyOf(payloads);
        NeoForgeNetworkHelper.types = Map.copyOf(types);
    }

    @Override
    public void sendToServer(Payload payload) {
        PacketDistributor.sendToServer(wrap(payload));
    }

    @Override
    public void sendToPlayer(ServerPlayer player, Payload payload) {
        CustomPacketPayload.Type<WirePayload> type = typeOf(payload);
        if (player.connection != null && player.connection.hasChannel(type)) {
            PacketDistributor.sendToPlayer(player, new WirePayload(type, payload));
        }
    }

    @Override
    public List<ServerPlayer> getPlayersTracking(Entity entity) {
        return entity.level() instanceof ServerLevel level
                ? level.getChunkSource().chunkMap.getPlayersWatching(entity)
                : List.of();
    }

    @Override
    @Nullable
    public Payload payloadOf(Object packet) {
        return packet instanceof ClientboundCustomPayloadPacket custom && custom.payload() instanceof WirePayload wire
                ? wire.payload()
                : null;
    }

    /** Mod-bus listener; the payloads were handed over during common init. */
    static void onRegisterPayloads(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar(protocolVersion);
        for (PayloadSpec<?> spec : payloads) {
            register(registrar, spec);
        }
    }

    private static WirePayload wrap(Payload payload) {
        return new WirePayload(typeOf(payload), payload);
    }

    private static CustomPacketPayload.Type<WirePayload> typeOf(Payload payload) {
        CustomPacketPayload.Type<WirePayload> type = types.get(payload.payloadId());
        if (type == null) {
            throw new IllegalArgumentException("Payload " + payload.payloadId() + " was never registered");
        }
        return type;
    }

    private static <T extends Payload> void register(PayloadRegistrar registrar, PayloadSpec<T> spec) {
        CustomPacketPayload.Type<WirePayload> type = types.get(spec.id());
        IPayloadHandler<WirePayload> handler = (wire, context) -> handle(spec, wire, context);
        if (spec.onServer() != null) {
            registrar.playToServer(type, WirePayload.codec(type, spec), handler);
        } else {
            registrar.playToClient(type, WirePayload.codec(type, spec), handler);
        }
    }

    /** Runs on the main thread of the receiving side (payload handlers default to it). */
    @SuppressWarnings("unchecked")
    private static <T extends Payload> void handle(PayloadSpec<T> spec, WirePayload wire, IPayloadContext context) {
        T payload = (T) wire.payload();
        if (context.flow().isServerbound()) {
            if (spec.onServer() != null && context.player() instanceof ServerPlayer player) {
                spec.onServer().accept(payload, player);
            }
        } else if (spec.onClient() != null) {
            spec.onClient().accept(payload);
        }
    }
}
