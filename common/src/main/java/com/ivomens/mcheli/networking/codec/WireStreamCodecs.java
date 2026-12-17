package com.ivomens.mcheli.networking.codec;

import net.minecraft.network.FriendlyByteBuf;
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
}
