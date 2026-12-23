package com.ivomens.mcheli.networking;

import com.ivomens.mcheli.networking.codec.WireCodec;
import com.ivomens.mcheli.util.Ids;
import net.minecraft.resources.ResourceLocation;

/**
 * The id, direction and codec of one message record. Ids are {@code mcheli:<feature>/<name>}. They
 * are not saved anywhere, so renaming one only needs a {@link Network#PROTOCOL} bump.
 * <p>
 * The codec writes the message's bytes after the id; {@link MessageRegistry} hands both to the loader's
 * networking.
 */
public record MessageType<M extends Message>(ResourceLocation id, Direction direction, WireCodec<M> codec) {

    private static final String NAMESPACE = "mcheli";

    public enum Direction { SERVERBOUND, CLIENTBOUND }

    public static <M extends ServerboundMessage> MessageType<M> serverbound(String name, WireCodec<M> codec) {
        return new MessageType<>(Ids.of(NAMESPACE, name), Direction.SERVERBOUND, codec);
    }

    public static <M extends ClientboundMessage> MessageType<M> clientbound(String name, WireCodec<M> codec) {
        return new MessageType<>(Ids.of(NAMESPACE, name), Direction.CLIENTBOUND, codec);
    }
}
