package com.ivomens.mcheli.networking;

import com.ivomens.mcheli.util.Ids;
import com.ivomens.mcheli.networking.codec.WireCodec;
import com.ivomens.mcheli.networking.codec.WireStreamCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * The id, direction and codec of one message record. Ids are {@code mcheli:<feature>/<name>}. They
 * are not saved anywhere, so renaming one only needs a {@link Network#PROTOCOL} bump.
 * <p>
 * The codec is a {@link WireCodec}; the payload registration gets it through
 * {@link WireStreamCodecs#toPayloadCodec}.
 */
public record MessageType<M extends Message>(CustomPacketPayload.Type<M> payloadType, Direction direction,
                                             WireCodec<M> codec) {

    private static final String NAMESPACE = "mcheli";

    public enum Direction { SERVERBOUND, CLIENTBOUND }

    public static <M extends ServerboundMessage> MessageType<M> serverbound(String name, WireCodec<M> codec) {
        return new MessageType<>(payloadType(name), Direction.SERVERBOUND, codec);
    }

    public static <M extends ClientboundMessage> MessageType<M> clientbound(String name, WireCodec<M> codec) {
        return new MessageType<>(payloadType(name), Direction.CLIENTBOUND, codec);
    }

    /**
     * TEMPORARY, until every message is declared with a {@link WireCodec} (docs/PORT_1_20_1.md, WP1c–f): a
     * message whose codec is still a {@code StreamCodec}. Its codec only works on a {@code RegistryFriendlyByteBuf}.
     */
    public static <M extends ServerboundMessage> MessageType<M> serverbound(
            String name, StreamCodec<? super RegistryFriendlyByteBuf, M> codec) {
        return serverbound(name, WireStreamCodecs.fromStreamCodec(codec));
    }

    /** TEMPORARY, like {@link #serverbound(String, StreamCodec)}. */
    public static <M extends ClientboundMessage> MessageType<M> clientbound(
            String name, StreamCodec<? super RegistryFriendlyByteBuf, M> codec) {
        return clientbound(name, WireStreamCodecs.fromStreamCodec(codec));
    }

    public ResourceLocation id() {
        return payloadType.id();
    }

    private static <M extends Message> CustomPacketPayload.Type<M> payloadType(String name) {
        return new CustomPacketPayload.Type<>(Ids.of(NAMESPACE, name));
    }
}
