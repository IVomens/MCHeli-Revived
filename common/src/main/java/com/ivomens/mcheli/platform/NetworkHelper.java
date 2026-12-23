package com.ivomens.mcheli.platform;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Registers MCHeli's play payloads with the loader and sends them.
 * <p>
 * Everything here is the same on every Minecraft version: a payload is a {@link Payload} with the id of its
 * type, and its bytes come from the spec's encoder and decoder on a {@link FriendlyByteBuf}. How the loader carries
 * them is its own business: on 1.21.1 a {@code CustomPacketPayload} per type, whose stream codec calls the spec;
 * on 1.20.1 a channel per type whose handler calls the spec on the packet's buffer. The bytes after the id are the
 * same either way.
 */
public interface NetworkHelper {

    /**
     * Hands over every payload type. A received payload goes to its spec's handler on the main thread
     * of the receiving side.
     */
    void registerPayloads(String protocolVersion, List<PayloadSpec<?>> payloads);

    void sendToServer(Payload payload);

    /** Skips players whose connection has no MCHeli channel (vanilla clients, fake players). */
    void sendToPlayer(ServerPlayer player, Payload payload);

    /** Players that currently track the entity, i.e. have it loaded on their client. Empty on a client level. */
    List<ServerPlayer> getPlayersTracking(Entity entity);

    /**
     * The MCHeli payload a packet carries, or null for any other packet: for code that watches what a connection
     * sends (the packet meter of the benchmarks, game tests).
     */
    @Nullable
    Payload payloadOf(Object packet);

    /**
     * One payload type, sent in one direction only. A payload the server receives has an
     * {@code onServer} handler, one the client receives an {@code onClient} handler; the other one is null.
     * The encoder writes the payload's bytes after the type id, the decoder reads them back.
     */
    record PayloadSpec<T extends Payload>(ResourceLocation id,
                                          BiConsumer<FriendlyByteBuf, T> encoder,
                                          Function<FriendlyByteBuf, T> decoder,
                                          @Nullable BiConsumer<T, ServerPlayer> onServer,
                                          @Nullable Consumer<T> onClient) {

        public PayloadSpec {
            if ((onServer == null) == (onClient == null)) {
                throw new IllegalArgumentException("Payload " + id + " needs exactly one receiving side");
            }
        }
    }
}
