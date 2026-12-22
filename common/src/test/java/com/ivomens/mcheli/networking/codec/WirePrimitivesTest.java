package com.ivomens.mcheli.networking.codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.UUID;

import static com.ivomens.mcheli.networking.codec.WireAssert.bothRefuseToDecode;
import static com.ivomens.mcheli.networking.codec.WireAssert.buffer;
import static com.ivomens.mcheli.networking.codec.WireAssert.encode;
import static com.ivomens.mcheli.networking.codec.WireAssert.sameAsVanilla;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/** Numbers, flags and the fixed-size vanilla values write the bytes vanilla's codecs write. */
class WirePrimitivesTest {

    private static final int SAMPLES = 5000;
    /** A position as three doubles, as the messages wrote it with {@code StreamCodec}. */
    private static final StreamCodec<ByteBuf, Vec3> VANILLA_VEC3 = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Vec3::x,
            ByteBufCodecs.DOUBLE, Vec3::y,
            ByteBufCodecs.DOUBLE, Vec3::z,
            Vec3::new);
    private static final int[] INT_EDGES = {0, 1, -1, 63, 64, 127, 128, 255, 256, 16383, 16384, 2097151, 2097152,
            268435455, 268435456, Integer.MAX_VALUE, Integer.MIN_VALUE, Short.MAX_VALUE, Short.MIN_VALUE};
    private static final long[] LONG_EDGES = {0L, 1L, -1L, 127L, 128L, Integer.MAX_VALUE, Integer.MIN_VALUE,
            0xFFFFFFFFL, 1L << 35, (1L << 56) - 1, 1L << 56, (1L << 63) - 1, Long.MIN_VALUE, Long.MAX_VALUE};
    private static final float[] FLOAT_EDGES = {0F, -0F, 1F, -1F, Float.MIN_VALUE, Float.MAX_VALUE,
            Float.MIN_NORMAL, Float.NaN, Float.POSITIVE_INFINITY, Float.NEGATIVE_INFINITY,
            Float.intBitsToFloat(0x7FC00001)};
    private static final double[] DOUBLE_EDGES = {0D, -0D, 1D, -1D, Double.MIN_VALUE, Double.MAX_VALUE,
            Double.MIN_NORMAL, Double.NaN, Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY, 1e300, -1e-300};

    private final Random random = new Random(20261217L);

    @Test
    void varIntAndInt() {
        for (int value : INT_EDGES) {
            sameAsVanilla(ByteBufCodecs.VAR_INT, WireCodec.VAR_INT, value);
            sameAsVanilla(ByteBufCodecs.INT, WireCodec.INT, value);
        }
        for (int i = 0; i < SAMPLES; i++) {
            int value = this.random.nextInt() >> this.random.nextInt(32);
            sameAsVanilla(ByteBufCodecs.VAR_INT, WireCodec.VAR_INT, value);
            sameAsVanilla(ByteBufCodecs.INT, WireCodec.INT, value);
        }
    }

    @Test
    void varIntSizeIsVanillasAndTheEncodedLength() {
        for (int i = 0; i < SAMPLES + INT_EDGES.length; i++) {
            int value = i < INT_EDGES.length ? INT_EDGES[i] : this.random.nextInt() >> this.random.nextInt(32);
            assertEquals(VarInt.getByteSize(value), WireCodec.varIntSize(value));
            assertEquals(encode(WireCodec.VAR_INT, value).length, WireCodec.varIntSize(value));
        }
    }

    @Test
    void unboxedIntCallsWriteTheSameBytes() {
        for (int value : INT_EDGES) {
            var buf = buffer();
            WireCodec.VAR_INT.encodeInt(buf, value);
            WireCodec.INT.encodeInt(buf, value);
            assertEquals(value, WireCodec.VAR_INT.decodeInt(buf));
            assertEquals(value, WireCodec.INT.decodeInt(buf));
            assertArrayEquals(encode(ByteBufCodecs.VAR_INT, value), encode(WireCodec.VAR_INT, value));
        }
    }

    @Test
    void varLong() {
        for (long value : LONG_EDGES) {
            sameAsVanilla(ByteBufCodecs.VAR_LONG, WireCodec.VAR_LONG, value);
        }
        for (int i = 0; i < SAMPLES; i++) {
            long value = this.random.nextLong() >> this.random.nextInt(64);
            sameAsVanilla(ByteBufCodecs.VAR_LONG, WireCodec.VAR_LONG, value);
        }
    }

    @Test
    void smallIntegersAndFlags() {
        for (int value = Byte.MIN_VALUE; value <= Byte.MAX_VALUE; value++) {
            sameAsVanilla(ByteBufCodecs.BYTE, WireCodec.BYTE, (byte) value);
        }
        for (int value : INT_EDGES) {
            sameAsVanilla(ByteBufCodecs.SHORT, WireCodec.SHORT, (short) value);
        }
        for (int i = 0; i < SAMPLES; i++) {
            sameAsVanilla(ByteBufCodecs.SHORT, WireCodec.SHORT, (short) this.random.nextInt());
        }
        sameAsVanilla(ByteBufCodecs.BOOL, WireCodec.BOOL, true);
        sameAsVanilla(ByteBufCodecs.BOOL, WireCodec.BOOL, false);
    }

    @Test
    void floatingPoint() {
        for (float value : FLOAT_EDGES) {
            sameAsVanilla(ByteBufCodecs.FLOAT, WireCodec.FLOAT, value);
        }
        for (double value : DOUBLE_EDGES) {
            sameAsVanilla(ByteBufCodecs.DOUBLE, WireCodec.DOUBLE, value);
        }
        for (int i = 0; i < SAMPLES; i++) {
            sameAsVanilla(ByteBufCodecs.FLOAT, WireCodec.FLOAT, Float.intBitsToFloat(this.random.nextInt()));
            sameAsVanilla(ByteBufCodecs.DOUBLE, WireCodec.DOUBLE, Double.longBitsToDouble(this.random.nextLong()));
        }
    }

    @Test
    void uuidBlockPosAndVec3() {
        sameAsVanilla(UUIDUtil.STREAM_CODEC, WireCodec.UUID, new UUID(0L, 0L));
        sameAsVanilla(UUIDUtil.STREAM_CODEC, WireCodec.UUID, new UUID(-1L, Long.MIN_VALUE));
        sameAsVanilla(BlockPos.STREAM_CODEC, WireCodec.BLOCK_POS, BlockPos.ZERO);
        sameAsVanilla(BlockPos.STREAM_CODEC, WireCodec.BLOCK_POS, new BlockPos(-33554432, -2048, -33554432));
        sameAsVanilla(BlockPos.STREAM_CODEC, WireCodec.BLOCK_POS, new BlockPos(33554431, 2047, 33554431));
        for (int i = 0; i < SAMPLES; i++) {
            UUID id = new UUID(this.random.nextLong(), this.random.nextLong());
            sameAsVanilla(UUIDUtil.STREAM_CODEC, WireCodec.UUID, id);
            BlockPos pos = new BlockPos(this.random.nextInt(1 << 26) - (1 << 25),
                    this.random.nextInt(1 << 12) - (1 << 11), this.random.nextInt(1 << 26) - (1 << 25));
            sameAsVanilla(BlockPos.STREAM_CODEC, WireCodec.BLOCK_POS, pos);
            sameAsVanilla(VANILLA_VEC3, WireCodec.VEC3, new Vec3(this.random.nextGaussian() * 1e4,
                    Double.longBitsToDouble(this.random.nextLong()), this.random.nextDouble()));
        }
        sameAsVanilla(VANILLA_VEC3, WireCodec.VEC3, new Vec3(Double.NaN, -0D, Double.NEGATIVE_INFINITY));
    }

    @Test
    void truncatedInputFailsInBoth() {
        byte[] unfinishedVarInt = {(byte) 0x80, (byte) 0x80};
        bothRefuseToDecode(ByteBufCodecs.VAR_INT, WireCodec.VAR_INT, unfinishedVarInt);
        bothRefuseToDecode(ByteBufCodecs.VAR_INT, WireCodec.VAR_INT, new byte[]{-1, -1, -1, -1, -1, 1});
        bothRefuseToDecode(ByteBufCodecs.VAR_LONG, WireCodec.VAR_LONG, unfinishedVarInt);
        bothRefuseToDecode(ByteBufCodecs.DOUBLE, WireCodec.DOUBLE, new byte[7]);
        bothRefuseToDecode(UUIDUtil.STREAM_CODEC, WireCodec.UUID, new byte[15]);
    }
}
