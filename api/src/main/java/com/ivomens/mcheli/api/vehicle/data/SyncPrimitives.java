package com.ivomens.mcheli.api.vehicle.data;

import net.minecraft.network.FriendlyByteBuf;

/**
 * The {@link SyncCodec}s of single numbers and flags: each a final class over the matching
 * {@link FriendlyByteBuf} call, which every supported Minecraft version has with the same bytes.
 */
final class SyncPrimitives {

    private SyncPrimitives() {
    }

    static final class Bool implements SyncCodec<Boolean> {

        static final Bool INSTANCE = new Bool();

        @Override
        public void encode(FriendlyByteBuf buf, Boolean value) {
            buf.writeBoolean(value);
        }

        @Override
        public Boolean decode(FriendlyByteBuf buf) {
            return buf.readBoolean();
        }
    }

    static final class Int8 implements SyncCodec<Byte> {

        static final Int8 INSTANCE = new Int8();

        @Override
        public void encode(FriendlyByteBuf buf, Byte value) {
            buf.writeByte(value);
        }

        @Override
        public Byte decode(FriendlyByteBuf buf) {
            return buf.readByte();
        }
    }

    static final class Int16 implements SyncCodec<Short> {

        static final Int16 INSTANCE = new Int16();

        @Override
        public void encode(FriendlyByteBuf buf, Short value) {
            buf.writeShort(value);
        }

        @Override
        public Short decode(FriendlyByteBuf buf) {
            return buf.readShort();
        }
    }

    static final class Int32 implements SyncCodec<Integer> {

        static final Int32 INSTANCE = new Int32();

        @Override
        public void encode(FriendlyByteBuf buf, Integer value) {
            buf.writeInt(value);
        }

        @Override
        public Integer decode(FriendlyByteBuf buf) {
            return buf.readInt();
        }
    }

    static final class VarInt implements SyncCodec<Integer> {

        static final VarInt INSTANCE = new VarInt();

        @Override
        public void encode(FriendlyByteBuf buf, Integer value) {
            buf.writeVarInt(value);
        }

        @Override
        public Integer decode(FriendlyByteBuf buf) {
            return buf.readVarInt();
        }
    }

    static final class Int64 implements SyncCodec<Long> {

        static final Int64 INSTANCE = new Int64();

        @Override
        public void encode(FriendlyByteBuf buf, Long value) {
            buf.writeLong(value);
        }

        @Override
        public Long decode(FriendlyByteBuf buf) {
            return buf.readLong();
        }
    }

    static final class VarLong implements SyncCodec<Long> {

        static final VarLong INSTANCE = new VarLong();

        @Override
        public void encode(FriendlyByteBuf buf, Long value) {
            buf.writeVarLong(value);
        }

        @Override
        public Long decode(FriendlyByteBuf buf) {
            return buf.readVarLong();
        }
    }

    static final class Float32 implements SyncCodec<Float> {

        static final Float32 INSTANCE = new Float32();

        @Override
        public void encode(FriendlyByteBuf buf, Float value) {
            buf.writeFloat(value);
        }

        @Override
        public Float decode(FriendlyByteBuf buf) {
            return buf.readFloat();
        }
    }

    static final class Float64 implements SyncCodec<Double> {

        static final Float64 INSTANCE = new Float64();

        @Override
        public void encode(FriendlyByteBuf buf, Double value) {
            buf.writeDouble(value);
        }

        @Override
        public Double decode(FriendlyByteBuf buf) {
            return buf.readDouble();
        }
    }
}
