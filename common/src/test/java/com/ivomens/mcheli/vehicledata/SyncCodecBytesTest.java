package com.ivomens.mcheli.vehicledata;

import com.ivomens.mcheli.util.Ids;
import com.ivomens.mcheli.api.vehicle.data.SyncCodec;
import com.ivomens.mcheli.networking.codec.WireCodec;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;
import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The API's {@link SyncCodec} writes the bytes of vanilla's {@code ByteBufCodecs} counterpart and of the mod's
 * own {@link WireCodec} of the same name, and reads theirs back to the same value, so the two codec families
 * cannot drift apart and addon sync traffic is what it was with {@code StreamCodec}.
 */
class SyncCodecBytesTest {

    private static final int SAMPLES = 2000;
    private static final String ALPHABET = "aZ09 _:/\u00e9\u00ff\u0100\u07ff\u0800\u4e2d\uffff";

    private final Random random = new Random(20261222L);

    private enum Kind { FIRST, SECOND, THIRD }

    private record Sample(int count, String name, Optional<UUID> owner, Kind kind) {
    }

    @Test
    void numbersAndFlags() {
        for (boolean value : new boolean[]{false, true}) {
            same(ByteBufCodecs.BOOL, SyncCodec.BOOL, WireCodec.BOOL, value);
        }
        for (int i = 0; i < SAMPLES; i++) {
            int anInt = this.random.nextInt() >> this.random.nextInt(32);
            long aLong = this.random.nextLong() >> this.random.nextInt(64);
            same(ByteBufCodecs.VAR_INT, SyncCodec.VAR_INT, WireCodec.VAR_INT, anInt);
            same(ByteBufCodecs.INT, SyncCodec.INT, WireCodec.INT, anInt);
            same(ByteBufCodecs.BYTE, SyncCodec.BYTE, WireCodec.BYTE, (byte) anInt);
            same(ByteBufCodecs.SHORT, SyncCodec.SHORT, WireCodec.SHORT, (short) anInt);
            same(ByteBufCodecs.VAR_LONG, SyncCodec.VAR_LONG, WireCodec.VAR_LONG, aLong);
            same(StreamCodec.<FriendlyByteBuf, Long>of(FriendlyByteBuf::writeLong, FriendlyByteBuf::readLong),
                    SyncCodec.LONG, null, aLong);
            same(ByteBufCodecs.FLOAT, SyncCodec.FLOAT, WireCodec.FLOAT, Float.intBitsToFloat(anInt));
            same(ByteBufCodecs.DOUBLE, SyncCodec.DOUBLE, WireCodec.DOUBLE, Double.longBitsToDouble(aLong));
        }
        for (int edge : new int[]{0, -1, 127, 128, 16383, 16384, Integer.MAX_VALUE, Integer.MIN_VALUE}) {
            same(ByteBufCodecs.VAR_INT, SyncCodec.VAR_INT, WireCodec.VAR_INT, edge);
            same(ByteBufCodecs.VAR_LONG, SyncCodec.VAR_LONG, WireCodec.VAR_LONG, (long) edge << 31);
        }
        same(ByteBufCodecs.VAR_LONG, SyncCodec.VAR_LONG, WireCodec.VAR_LONG, Long.MIN_VALUE);
        same(ByteBufCodecs.FLOAT, SyncCodec.FLOAT, WireCodec.FLOAT, Float.NaN);
    }

    @Test
    void stringsUpToTheirBound() {
        for (int max : new int[]{0, 1, 16, 255, Short.MAX_VALUE}) {
            StreamCodec<FriendlyByteBuf, String> vanilla = ByteBufCodecs.stringUtf8(max).cast();
            SyncCodec<String> sync = SyncCodec.utf(max);
            same(vanilla, sync, WireCodec.utf(max), "");
            same(vanilla, sync, WireCodec.utf(max), "x".repeat(max));
            same(vanilla, sync, WireCodec.utf(max), "\u4e2d".repeat(max));
            assertThrows(RuntimeException.class, () -> encode(sync, "x".repeat(max + 1)));
            byte[] tooLong = encode(SyncCodec.utf(max + 1), "x".repeat(max + 1));
            assertThrows(RuntimeException.class, () -> sync.decode(buffer(tooLong)));
        }
        for (int i = 0; i < SAMPLES; i++) {
            int max = 1 + this.random.nextInt(64);
            String text = randomText(this.random.nextInt(max + 1));
            if (text.length() <= max) {
                same(ByteBufCodecs.stringUtf8(max).cast(), SyncCodec.utf(max), WireCodec.utf(max), text);
            }
        }
        same(ByteBufCodecs.STRING_UTF8, SyncCodec.STRING_UTF8, WireCodec.STRING_UTF8,
                "\ud83d\ude80".repeat(Short.MAX_VALUE / 2));
    }

    @Test
    void vanillaValues() {
        for (int i = 0; i < 200; i++) {
            same(UUIDUtil.STREAM_CODEC, SyncCodec.UUID, WireCodec.UUID,
                    new UUID(this.random.nextLong(), this.random.nextLong()));
            BlockPos pos = new BlockPos(this.random.nextInt(60_000_000) - 30_000_000, this.random.nextInt(4064) - 2032,
                    this.random.nextInt(60_000_000) - 30_000_000);
            same(BlockPos.STREAM_CODEC, SyncCodec.BLOCK_POS, WireCodec.BLOCK_POS, pos);
            Vec3 vec = new Vec3(this.random.nextGaussian() * 1e4, this.random.nextGaussian(),
                    -this.random.nextDouble());
            same(null, SyncCodec.VEC3, WireCodec.VEC3, vec);
        }
        for (String id : new String[]{"minecraft:stone", "mcheli:weapon/a-10_gau8", "a:b", "x.y:z/w.v_u-t"}) {
            same(ResourceLocation.STREAM_CODEC, SyncCodec.ID, WireCodec.ID, Ids.parse(id));
        }
        byte[] badId = encode(SyncCodec.STRING_UTF8, "Bad:Id");
        assertThrows(RuntimeException.class, () -> SyncCodec.ID.decode(buffer(badId)));
    }

    @Test
    void listsUpToTheirBound() {
        StreamCodec<FriendlyByteBuf, List<Integer>> vanilla = ByteBufCodecs.<FriendlyByteBuf, Integer, List<Integer>>
                collection(ArrayList::new, ByteBufCodecs.VAR_INT, 64);
        SyncCodec<List<Integer>> sync = SyncCodec.list(SyncCodec.VAR_INT, 64);
        WireCodec<List<Integer>> wire = WireCodec.list(WireCodec.VAR_INT, 64);
        for (int i = 0; i < SAMPLES / 4; i++) {
            List<Integer> value = new ArrayList<>();
            int size = this.random.nextInt(65);
            for (int j = 0; j < size; j++) {
                value.add(this.random.nextInt() >> this.random.nextInt(32));
            }
            same(vanilla, sync, wire, value);
        }
        List<Integer> tooMany = new ArrayList<>(Collections.nCopies(65, 7));
        assertThrows(RuntimeException.class, () -> encode(sync, tooMany));
        assertThrows(RuntimeException.class,
                () -> sync.decode(buffer(encode(SyncCodec.list(SyncCodec.VAR_INT, 65), tooMany))));
        assertThrows(RuntimeException.class, () -> sync.decode(buffer(new byte[]{-1, -1, -1, -1, 15})));
        assertThrows(UnsupportedOperationException.class, () -> sync.decode(buffer(encode(sync, List.of(1)))).add(2));
    }

    @Test
    void optionalValuesAndEnums() {
        StreamCodec<FriendlyByteBuf, Optional<UUID>> vanilla = ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC).cast();
        SyncCodec<Optional<UUID>> sync = SyncCodec.optional(SyncCodec.UUID);
        WireCodec<Optional<UUID>> wire = WireCodec.optional(WireCodec.UUID);
        same(vanilla, sync, wire, Optional.empty());
        same(vanilla, sync, wire, Optional.of(new UUID(this.random.nextLong(), this.random.nextLong())));

        StreamCodec<FriendlyByteBuf, Kind> byOrdinal = ByteBufCodecs.VAR_INT.<Kind>map(o -> Kind.values()[o],
                Kind::ordinal).cast();
        for (Kind kind : Kind.values()) {
            same(byOrdinal, SyncCodec.enumOf(Kind.class), WireCodec.enumOf(Kind.class), kind);
        }
        assertThrows(RuntimeException.class, () -> SyncCodec.enumOf(Kind.class).decode(buffer(new byte[]{3})));
    }

    @Test
    void compositesMapsAndHandWritten() {
        StreamCodec<FriendlyByteBuf, Sample> vanilla = StreamCodec.composite(
                ByteBufCodecs.VAR_INT, Sample::count,
                ByteBufCodecs.stringUtf8(16), Sample::name,
                ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), Sample::owner,
                ByteBufCodecs.VAR_INT.map(o -> Kind.values()[o], Kind::ordinal), Sample::kind,
                Sample::new);
        SyncCodec<Sample> sync = SyncCodec.composite(
                SyncCodec.VAR_INT, Sample::count,
                SyncCodec.utf(16), Sample::name,
                SyncCodec.optional(SyncCodec.UUID), Sample::owner,
                SyncCodec.enumOf(Kind.class), Sample::kind,
                Sample::new);
        WireCodec<Sample> wire = WireCodec.composite(
                WireCodec.VAR_INT, Sample::count,
                WireCodec.utf(16), Sample::name,
                WireCodec.optional(WireCodec.UUID), Sample::owner,
                WireCodec.enumOf(Kind.class), Sample::kind,
                Sample::new);
        same(vanilla, sync, wire, new Sample(300, "Viper", Optional.empty(), Kind.SECOND));
        same(vanilla, sync, wire, new Sample(-1, "", Optional.of(new UUID(1, 2)), Kind.THIRD));

        same(ByteBufCodecs.VAR_INT.map(Integer::toBinaryString, s -> Integer.parseInt(s, 2)),
                SyncCodec.VAR_INT.map(Integer::toBinaryString, s -> Integer.parseInt(s, 2)),
                WireCodec.VAR_INT.map(Integer::toBinaryString, s -> Integer.parseInt(s, 2)), "101101");
        same(StreamCodec.<FriendlyByteBuf, Integer>of((buf, v) -> buf.writeVarInt(v * 2), buf -> buf.readVarInt() / 2),
                SyncCodec.<Integer>of((buf, v) -> buf.writeVarInt(v * 2), buf -> buf.readVarInt() / 2),
                WireCodec.<Integer>of((buf, v) -> buf.writeVarInt(v * 2), buf -> buf.readVarInt() / 2), 4000);

        SyncCodec<String> three = SyncCodec.<String, Boolean, String, Byte>composite(
                SyncCodec.BOOL, s -> s.startsWith("t"),
                SyncCodec.utf(8), Function.identity(),
                SyncCodec.BYTE, s -> (byte) s.length(),
                (flag, text, length) -> text);
        assertArrayEquals(new byte[]{1, 3, 't', 'w', 'o', 3}, encode(three, "two"));
    }

    @Test
    void aWireCodecIsASyncCodec() {
        SyncCodec<List<String>> wire = WireCodec.list(WireCodec.utf(10), 4);
        List<String> value = List.of("a", "\u4e2d\u6587", "");
        assertArrayEquals(encode(SyncCodec.list(SyncCodec.utf(10), 4), value), encode(wire, value));
    }

    /**
     * The codecs write the same bytes for {@code value}; each of them reads every one's bytes back to
     * {@code value}, using them all up. A null vanilla or wire codec is left out.
     */
    private static <T> void same(StreamCodec<? super FriendlyByteBuf, T> vanilla, SyncCodec<T> sync,
                                 WireCodec<T> wire, T value) {
        byte[] bytes = encode(sync, value);
        if (vanilla != null) {
            FriendlyByteBuf buf = buffer();
            vanilla.encode(buf, value);
            assertArrayEquals(ByteBufUtil.getBytes(buf), bytes, () -> "vanilla bytes of " + value);
            FriendlyByteBuf read = buffer(bytes);
            assertRead(value, vanilla.decode(read), read);
        }
        if (wire != null) {
            assertArrayEquals(encode(wire, value), bytes, () -> "wire bytes of " + value);
            FriendlyByteBuf read = buffer(bytes);
            assertRead(value, wire.decode(read), read);
        }
        FriendlyByteBuf read = buffer(bytes);
        assertRead(value, sync.decode(read), read);
    }

    private static <T> void assertRead(T expected, T actual, FriendlyByteBuf buf) {
        assertTrue(Objects.deepEquals(expected, actual), () -> "read " + actual + " instead of " + expected);
        assertEquals(0, buf.readableBytes(), () -> "bytes left after " + expected);
    }

    static <T> byte[] encode(SyncCodec<T> codec, T value) {
        FriendlyByteBuf buf = buffer();
        codec.encode(buf, value);
        return ByteBufUtil.getBytes(buf);
    }

    static FriendlyByteBuf buffer() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }

    static FriendlyByteBuf buffer(byte[] bytes) {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
    }

    private String randomText(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            text.append(ALPHABET.charAt(this.random.nextInt(ALPHABET.length())));
        }
        return text.toString();
    }
}
