package com.ivomens.mcheli.networking.codec;

import io.netty.buffer.ByteBufUtil;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.nio.charset.StandardCharsets;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * Strings, byte arrays, the vanilla value types messages carry, and the codecs that wrap other codecs or
 * functions. The error messages are vanilla's, so a refused message reads the same in the log.
 */
final class ValueCodecs {

    private ValueCodecs() {
    }

    /**
     * Like vanilla's {@code Utf8String}: the length in UTF-8 bytes as a VarInt, then the bytes. Netty encodes
     * the string in both, so even unpaired surrogates come out the same.
     */
    static final class Utf8Codec implements WireCodec<String> {

        private final int maxLength;
        private final int maxBytes;

        Utf8Codec(int maxLength) {
            this.maxLength = maxLength;
            this.maxBytes = ByteBufUtil.utf8MaxBytes(maxLength);
        }

        @Override
        public void encode(FriendlyByteBuf buf, String value) {
            if (value.length() > this.maxLength) {
                throw new EncoderException("String too big (was " + value.length() + " characters, max "
                        + this.maxLength + ")");
            }
            int bytes = ByteBufUtil.utf8Bytes(value);
            if (bytes > this.maxBytes) {
                throw new EncoderException("String too big (was " + bytes + " bytes encoded, max " + this.maxBytes
                        + ")");
            }
            buf.writeVarInt(bytes);
            buf.writeCharSequence(value, StandardCharsets.UTF_8);
        }

        @Override
        public String decode(FriendlyByteBuf buf) {
            int bytes = buf.readVarInt();
            if (bytes > this.maxBytes) {
                throw new DecoderException("The received encoded string buffer length is longer than maximum allowed ("
                        + bytes + " > " + this.maxBytes + ")");
            }
            if (bytes < 0) {
                throw new DecoderException(
                        "The received encoded string buffer length is less than zero! Weird string!");
            }
            int readable = buf.readableBytes();
            if (bytes > readable) {
                throw new DecoderException("Not enough bytes in buffer, expected " + bytes + ", but got " + readable);
            }
            String value = buf.toString(buf.readerIndex(), bytes, StandardCharsets.UTF_8);
            buf.skipBytes(bytes);
            if (value.length() > this.maxLength) {
                throw new DecoderException("The received string length is longer than maximum allowed ("
                        + value.length() + " > " + this.maxLength + ")");
            }
            return value;
        }
    }

    /** Like vanilla's {@code ByteBufCodecs.byteArray}: the length as a VarInt, then the bytes. */
    static final class ByteArrayCodec implements WireCodec<byte[]> {

        private final int maxBytes;

        ByteArrayCodec(int maxBytes) {
            this.maxBytes = maxBytes;
        }

        @Override
        public void encode(FriendlyByteBuf buf, byte[] value) {
            if (value.length > this.maxBytes) {
                throw new EncoderException("ByteArray with size " + value.length + " is bigger than allowed "
                        + this.maxBytes);
            }
            buf.writeVarInt(value.length);
            buf.writeBytes(value);
        }

        @Override
        public byte[] decode(FriendlyByteBuf buf) {
            int length = buf.readVarInt();
            if (length > this.maxBytes) {
                throw new DecoderException("ByteArray with size " + length + " is bigger than allowed "
                        + this.maxBytes);
            }
            if (length < 0 || length > buf.readableBytes()) {
                throw new DecoderException("ByteArray with size " + length + " but " + buf.readableBytes()
                        + " bytes left");
            }
            byte[] value = new byte[length];
            buf.readBytes(value);
            return value;
        }
    }

    static final class UuidCodec implements WireCodec<java.util.UUID> {

        static final UuidCodec INSTANCE = new UuidCodec();

        @Override
        public void encode(FriendlyByteBuf buf, java.util.UUID value) {
            buf.writeLong(value.getMostSignificantBits());
            buf.writeLong(value.getLeastSignificantBits());
        }

        @Override
        public java.util.UUID decode(FriendlyByteBuf buf) {
            long most = buf.readLong();
            return new java.util.UUID(most, buf.readLong());
        }
    }

    static final class BlockPosCodec implements WireCodec<BlockPos> {

        static final BlockPosCodec INSTANCE = new BlockPosCodec();

        @Override
        public void encode(FriendlyByteBuf buf, BlockPos value) {
            buf.writeLong(value.asLong());
        }

        @Override
        public BlockPos decode(FriendlyByteBuf buf) {
            return BlockPos.of(buf.readLong());
        }
    }

    /** Like vanilla's {@code ResourceLocation.STREAM_CODEC}: the id as a string of at most 32767 characters. */
    static final class IdCodec implements WireCodec<ResourceLocation> {

        static final IdCodec INSTANCE = new IdCodec();

        private final Utf8Codec text = new Utf8Codec(Short.MAX_VALUE);

        @Override
        public void encode(FriendlyByteBuf buf, ResourceLocation value) {
            this.text.encode(buf, value.toString());
        }

        @Override
        public ResourceLocation decode(FriendlyByteBuf buf) {
            String text = this.text.decode(buf);
            ResourceLocation id = ResourceLocation.tryParse(text);
            if (id == null) {
                throw new DecoderException("Not a valid resource location: " + text);
            }
            return id;
        }
    }

    static final class Vec3Codec implements WireCodec<Vec3> {

        static final Vec3Codec INSTANCE = new Vec3Codec();

        @Override
        public void encode(FriendlyByteBuf buf, Vec3 value) {
            buf.writeDouble(value.x);
            buf.writeDouble(value.y);
            buf.writeDouble(value.z);
        }

        @Override
        public Vec3 decode(FriendlyByteBuf buf) {
            double x = buf.readDouble();
            double y = buf.readDouble();
            return new Vec3(x, y, buf.readDouble());
        }
    }

    static final class Mapped<S, T> implements WireCodec<T> {

        private final WireCodec<S> codec;
        private final Function<? super S, ? extends T> to;
        private final Function<? super T, ? extends S> from;

        Mapped(WireCodec<S> codec, Function<? super S, ? extends T> to, Function<? super T, ? extends S> from) {
            this.codec = codec;
            this.to = to;
            this.from = from;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec.encode(buf, this.from.apply(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            return this.to.apply(this.codec.decode(buf));
        }
    }

    static final class Custom<T> implements WireCodec<T> {

        private final BiConsumer<FriendlyByteBuf, T> encoder;
        private final Function<FriendlyByteBuf, T> decoder;

        Custom(BiConsumer<FriendlyByteBuf, T> encoder, Function<FriendlyByteBuf, T> decoder) {
            this.encoder = encoder;
            this.decoder = decoder;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.encoder.accept(buf, value);
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            return this.decoder.apply(buf);
        }
    }

    static final class Unit<T> implements WireCodec<T> {

        private final T value;

        Unit(T value) {
            this.value = value;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            if (!value.equals(this.value)) {
                throw new IllegalStateException("Can't encode '" + value + "', expected '" + this.value + "'");
            }
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            return this.value;
        }
    }
}
