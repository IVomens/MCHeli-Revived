package com.ivomens.mcheli.networking.codec;

import net.minecraft.network.FriendlyByteBuf;

import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

/**
 * The codecs of single numbers and flags, each a final class over the matching {@link FriendlyByteBuf}
 * call. VarInt and VarLong go through {@code writeVarInt}/{@code writeVarLong}, which both supported
 * versions have and which write the same bytes as vanilla's {@code VarInt}/{@code VarLong}.
 */
final class PrimitiveCodecs {

    static final int VAR_INT_MAX_BYTES = 5;
    static final int VAR_INT_BITS_PER_BYTE = 7;

    private PrimitiveCodecs() {
    }

    static final class VarIntCodec implements WireCodec.OfInt {

        static final VarIntCodec INSTANCE = new VarIntCodec();

        @Override
        public void encodeInt(FriendlyByteBuf buf, int value) {
            buf.writeVarInt(value);
        }

        @Override
        public int decodeInt(FriendlyByteBuf buf) {
            return buf.readVarInt();
        }
    }

    static final class IntCodec implements WireCodec.OfInt {

        static final IntCodec INSTANCE = new IntCodec();

        @Override
        public void encodeInt(FriendlyByteBuf buf, int value) {
            buf.writeInt(value);
        }

        @Override
        public int decodeInt(FriendlyByteBuf buf) {
            return buf.readInt();
        }
    }

    static final class VarLongCodec implements WireCodec<Long> {

        static final VarLongCodec INSTANCE = new VarLongCodec();

        @Override
        public void encode(FriendlyByteBuf buf, Long value) {
            buf.writeVarLong(value);
        }

        @Override
        public Long decode(FriendlyByteBuf buf) {
            return buf.readVarLong();
        }
    }

    static final class BoolCodec implements WireCodec<Boolean> {

        static final BoolCodec INSTANCE = new BoolCodec();

        @Override
        public void encode(FriendlyByteBuf buf, Boolean value) {
            buf.writeBoolean(value);
        }

        @Override
        public Boolean decode(FriendlyByteBuf buf) {
            return buf.readBoolean();
        }
    }

    static final class ByteCodec implements WireCodec<Byte> {

        static final ByteCodec INSTANCE = new ByteCodec();

        @Override
        public void encode(FriendlyByteBuf buf, Byte value) {
            buf.writeByte(value);
        }

        @Override
        public Byte decode(FriendlyByteBuf buf) {
            return buf.readByte();
        }
    }

    static final class ShortCodec implements WireCodec<Short> {

        static final ShortCodec INSTANCE = new ShortCodec();

        @Override
        public void encode(FriendlyByteBuf buf, Short value) {
            buf.writeShort(value);
        }

        @Override
        public Short decode(FriendlyByteBuf buf) {
            return buf.readShort();
        }
    }

    static final class FloatCodec implements WireCodec<Float> {

        static final FloatCodec INSTANCE = new FloatCodec();

        @Override
        public void encode(FriendlyByteBuf buf, Float value) {
            buf.writeFloat(value);
        }

        @Override
        public Float decode(FriendlyByteBuf buf) {
            return buf.readFloat();
        }
    }

    static final class DoubleCodec implements WireCodec<Double> {

        static final DoubleCodec INSTANCE = new DoubleCodec();

        @Override
        public void encode(FriendlyByteBuf buf, Double value) {
            buf.writeDouble(value);
        }

        @Override
        public Double decode(FriendlyByteBuf buf) {
            return buf.readDouble();
        }
    }

    /** An int codec seen as another type, with no {@link Integer} in between. */
    static final class MappedInt<T> implements WireCodec<T> {

        private final WireCodec.OfInt codec;
        private final IntFunction<? extends T> to;
        private final ToIntFunction<? super T> from;

        MappedInt(WireCodec.OfInt codec, IntFunction<? extends T> to, ToIntFunction<? super T> from) {
            this.codec = codec;
            this.to = to;
            this.from = from;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec.encodeInt(buf, this.from.applyAsInt(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            return this.to.apply(this.codec.decodeInt(buf));
        }
    }
}
