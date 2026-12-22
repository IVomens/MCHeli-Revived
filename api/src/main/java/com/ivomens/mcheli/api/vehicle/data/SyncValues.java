package com.ivomens.mcheli.api.vehicle.data;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Function;

/**
 * The {@link SyncCodec}s of strings and of the vanilla values addons sync, and the codecs that wrap other codecs
 * or functions. Strings, UUIDs, block positions and ids go through vanilla's own {@link FriendlyByteBuf} methods,
 * which every supported version has and which write what vanilla's stream codecs for them write.
 */
final class SyncValues {

    private SyncValues() {
    }

    /** The length in UTF-8 bytes as a VarInt, then the bytes; both bounds checked by vanilla. */
    static final class Utf8 implements SyncCodec<String> {

        private final int maxLength;

        Utf8(int maxLength) {
            if (maxLength < 0) {
                throw new IllegalArgumentException("maxLength " + maxLength + " is negative");
            }
            this.maxLength = maxLength;
        }

        @Override
        public void encode(FriendlyByteBuf buf, String value) {
            buf.writeUtf(value, this.maxLength);
        }

        @Override
        public String decode(FriendlyByteBuf buf) {
            return buf.readUtf(this.maxLength);
        }
    }

    static final class Uuid implements SyncCodec<java.util.UUID> {

        static final Uuid INSTANCE = new Uuid();

        @Override
        public void encode(FriendlyByteBuf buf, java.util.UUID value) {
            buf.writeUUID(value);
        }

        @Override
        public java.util.UUID decode(FriendlyByteBuf buf) {
            return buf.readUUID();
        }
    }

    static final class Pos implements SyncCodec<BlockPos> {

        static final Pos INSTANCE = new Pos();

        @Override
        public void encode(FriendlyByteBuf buf, BlockPos value) {
            buf.writeBlockPos(value);
        }

        @Override
        public BlockPos decode(FriendlyByteBuf buf) {
            return buf.readBlockPos();
        }
    }

    static final class Id implements SyncCodec<ResourceLocation> {

        static final Id INSTANCE = new Id();

        @Override
        public void encode(FriendlyByteBuf buf, ResourceLocation value) {
            buf.writeResourceLocation(value);
        }

        @Override
        public ResourceLocation decode(FriendlyByteBuf buf) {
            return buf.readResourceLocation();
        }
    }

    static final class Vector implements SyncCodec<Vec3> {

        static final Vector INSTANCE = new Vector();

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

    static final class Mapped<S, T> implements SyncCodec<T> {

        private final SyncCodec<S> codec;
        private final Function<? super S, ? extends T> to;
        private final Function<? super T, ? extends S> from;

        Mapped(SyncCodec<S> codec, Function<? super S, ? extends T> to, Function<? super T, ? extends S> from) {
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

    static final class Custom<T> implements SyncCodec<T> {

        private final BiConsumer<FriendlyByteBuf, T> encoder;
        private final Function<FriendlyByteBuf, T> decoder;

        Custom(BiConsumer<FriendlyByteBuf, T> encoder, Function<FriendlyByteBuf, T> decoder) {
            this.encoder = Objects.requireNonNull(encoder, "encoder");
            this.decoder = Objects.requireNonNull(decoder, "decoder");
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
}
