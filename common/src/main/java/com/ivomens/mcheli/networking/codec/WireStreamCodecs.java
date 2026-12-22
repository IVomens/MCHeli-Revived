package com.ivomens.mcheli.networking.codec;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

/**
 * Hands a {@link WireCodec} to vanilla's payload registration, which takes a {@code StreamCodec}. This is
 * the only class of the package that names a type 1.20.1 lacks: it belongs to the 1.21.1 side of the
 * networking seam and moves there once the version overlays exist (docs/PORT_1_20_1.md, "WireCodec").
 */
public final class WireStreamCodecs {

    private WireStreamCodecs() {
    }

    /** The codec as a {@code StreamCodec} on any {@link FriendlyByteBuf}, such as a {@code RegistryFriendlyByteBuf}. */
    public static <B extends FriendlyByteBuf, T> StreamCodec<B, T> toStreamCodec(WireCodec<T> codec) {
        return new Adapter<>(codec);
    }

    /**
     * What the payload registration gets for a message codec: the adapter of {@link #toStreamCodec}, or, for a
     * message not converted yet, the {@code StreamCodec} it was declared with, unwrapped again.
     */
    @SuppressWarnings("unchecked")
    public static <T> StreamCodec<RegistryFriendlyByteBuf, T> toPayloadCodec(WireCodec<T> codec) {
        if (codec instanceof Unconverted<?> unconverted) {
            return (StreamCodec<RegistryFriendlyByteBuf, T>) unconverted.codec();
        }
        return toStreamCodec(codec);
    }

    /**
     * TEMPORARY, for the move off {@code StreamCodec} (WP1c–f): a message codec still declared as a
     * {@code StreamCodec} seen as a {@link WireCodec}. It only works on the {@code RegistryFriendlyByteBuf} the
     * 1.21.1 transport and the tests hand it. Delete it with the last {@code StreamCodec} message declaration.
     */
    public static <T> WireCodec<T> fromStreamCodec(StreamCodec<? super RegistryFriendlyByteBuf, T> codec) {
        return new Unconverted<>(codec.cast());
    }

    private record Adapter<B extends FriendlyByteBuf, T>(WireCodec<T> codec) implements StreamCodec<B, T> {

        @Override
        public T decode(B buf) {
            return this.codec.decode(buf);
        }

        @Override
        public void encode(B buf, T value) {
            this.codec.encode(buf, value);
        }
    }

    private record Unconverted<T>(StreamCodec<RegistryFriendlyByteBuf, T> codec) implements WireCodec<T> {

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec.encode((RegistryFriendlyByteBuf) buf, value);
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            return this.codec.decode((RegistryFriendlyByteBuf) buf);
        }
    }
}
