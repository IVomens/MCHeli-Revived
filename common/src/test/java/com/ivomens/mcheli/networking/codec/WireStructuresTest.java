package com.ivomens.mcheli.networking.codec;

import com.ivomens.mcheli.util.Ids;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import static com.ivomens.mcheli.networking.codec.WireAssert.bothRefuseToDecode;
import static com.ivomens.mcheli.networking.codec.WireAssert.bothRefuseToEncode;
import static com.ivomens.mcheli.networking.codec.WireAssert.encode;
import static com.ivomens.mcheli.networking.codec.WireAssert.sameAsVanilla;
import static com.ivomens.mcheli.networking.codec.WireAssert.sameBytesAndDecoding;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Strings, byte arrays, lists, optional values, enums, ids and mapped codecs against vanilla's. */
class WireStructuresTest {

    private static final int SAMPLES = 2000;
    /** Characters of every UTF-8 length, an unpaired surrogate of each kind and a pair. */
    private static final String ALPHABET = "aZ09 _:/\u00e9\u00ff\u0100\u07ff\u0800\u4e2d\uffff\ud83d\ude80\ud800\udfff";

    private final Random random = new Random(1217L);

    private enum Kind { FIRST, SECOND, THIRD }

    @Test
    void stringsUpToTheirBound() {
        for (int max : new int[]{0, 1, 16, 255, Short.MAX_VALUE}) {
            StreamCodec<FriendlyByteBuf, String> vanilla = ByteBufCodecs.stringUtf8(max).cast();
            WireCodec<String> wire = WireCodec.utf(max);
            sameAsVanilla(vanilla, wire, "");
            sameAsVanilla(vanilla, wire, "x".repeat(max));
            sameAsVanilla(vanilla, wire, "\u4e2d".repeat(max));
            bothRefuseToEncode(vanilla, wire, "x".repeat(max + 1));
            byte[] tooLong = encode(WireCodec.utf(max + 1), "x".repeat(max + 1));
            bothRefuseToDecode(vanilla, wire, tooLong);
        }
        sameAsVanilla(ByteBufCodecs.STRING_UTF8, WireCodec.STRING_UTF8, "\ud83d\ude80".repeat(Short.MAX_VALUE / 2));
        bothRefuseToDecode(ByteBufCodecs.STRING_UTF8, WireCodec.STRING_UTF8, new byte[]{5, 'a', 'b'});
    }

    @Test
    void randomStringsIncludingMalformedOnes() {
        for (int i = 0; i < SAMPLES; i++) {
            int max = 1 + this.random.nextInt(64);
            String text = randomText(this.random.nextInt(max + 1));
            if (text.length() > max) {
                continue;
            }
            sameBytesAndDecoding(ByteBufCodecs.stringUtf8(max), WireCodec.utf(max), text);
        }
        String[] malformed = {"\ud800", "\udfff", "\ud800a", "\ud800\u00e9", "\ud800\ud800\udc00", "a\ud83d"};
        for (String text : malformed) {
            sameBytesAndDecoding(ByteBufCodecs.STRING_UTF8, WireCodec.STRING_UTF8, text);
        }
    }

    @Test
    void byteArrays() {
        for (int max : new int[]{0, 1, 300, 32768}) {
            for (int length : new int[]{0, max / 2, max}) {
                byte[] value = new byte[length];
                this.random.nextBytes(value);
                sameAsVanilla(ByteBufCodecs.byteArray(max), WireCodec.bytes(max), value);
            }
            bothRefuseToEncode(ByteBufCodecs.byteArray(max), WireCodec.bytes(max), new byte[max + 1]);
            byte[] tooLong = encode(WireCodec.bytes(max + 1), new byte[max + 1]);
            bothRefuseToDecode(ByteBufCodecs.byteArray(max), WireCodec.bytes(max), tooLong);
        }
    }

    @Test
    void listsUpToTheirBound() {
        WireCodec<List<Integer>> wire = WireCodec.list(WireCodec.VAR_INT, 64);
        StreamCodec<FriendlyByteBuf, List<Integer>> vanilla = ByteBufCodecs.VAR_INT.<FriendlyByteBuf>cast().apply(ByteBufCodecs.list(64));
        for (int i = 0; i < SAMPLES; i++) {
            List<Integer> value = new ArrayList<>();
            int size = this.random.nextInt(65);
            for (int j = 0; j < size; j++) {
                value.add(this.random.nextInt() >> this.random.nextInt(32));
            }
            sameAsVanilla(vanilla, wire, value);
        }
        List<Integer> tooMany = new ArrayList<>(Collections.nCopies(65, 7));
        bothRefuseToEncode(vanilla, wire, tooMany);
        bothRefuseToDecode(vanilla, wire, encode(WireCodec.list(WireCodec.VAR_INT, 65), tooMany));
        assertThrows(UnsupportedOperationException.class,
                () -> wire.decode(WireAssert.buffer(encode(wire, List.of(1, 2)))).add(3));
        sameAsVanilla(ByteBufCodecs.stringUtf8(8).apply(ByteBufCodecs.list(3)).apply(ByteBufCodecs.list(3)),
                WireCodec.list(WireCodec.list(WireCodec.utf(8), 3), 3),
                List.of(List.of("a", "bc"), List.of(), List.of("d")));
    }

    @Test
    void optionalValues() {
        StreamCodec<FriendlyByteBuf, Optional<UUID>> vanilla = ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC).cast();
        WireCodec<Optional<UUID>> wire = WireCodec.optional(WireCodec.UUID);
        sameAsVanilla(vanilla, wire, Optional.empty());
        for (int i = 0; i < 100; i++) {
            sameAsVanilla(vanilla, wire, Optional.of(new UUID(this.random.nextLong(), this.random.nextLong())));
        }
    }

    @Test
    void enumsByOrdinal() {
        for (Kind kind : Kind.values()) {
            sameAsVanilla(vanillaEnum(Kind.class), WireCodec.enumOf(Kind.class), kind);
        }
        bothRefuseToDecode(vanillaEnum(Kind.class), WireCodec.enumOf(Kind.class), new byte[]{3});
        bothRefuseToDecode(vanillaEnum(Kind.class), WireCodec.enumOf(Kind.class), new byte[]{-1, -1, -1, -1, 15});
    }

    @Test
    void resourceLocations() {
        for (String id : new String[]{"minecraft:stone", "mcheli:weapon/a-10_gau8", "a:b", "x.y:z/w.v_u-t"}) {
            sameAsVanilla(ResourceLocation.STREAM_CODEC, WireCodec.ID, Ids.parse(id));
        }
        bothRefuseToDecode(ResourceLocation.STREAM_CODEC, WireCodec.ID, encode(WireCodec.STRING_UTF8, "Bad:Id"));
        bothRefuseToDecode(ResourceLocation.STREAM_CODEC, WireCodec.ID, encode(WireCodec.STRING_UTF8, "a:b c"));
    }

    @Test
    void unitMapAndHandWritten() {
        sameAsVanilla(StreamCodec.unit("only"), WireCodec.unit("only"), "only");
        bothRefuseToEncode(StreamCodec.unit("only"), WireCodec.unit("only"), "other");
        for (int value : new int[]{0, -1, 1000, Integer.MIN_VALUE}) {
            sameAsVanilla(ByteBufCodecs.VAR_INT.map(Wrapped::new, Wrapped::value),
                    WireCodec.VAR_INT.mapInt(Wrapped::new, Wrapped::value), new Wrapped(value));
            sameAsVanilla(
                    ByteBufCodecs.SHORT.map(mask -> new Wrapped(mask & 0xFFFF), wrapped -> (short) wrapped.value()),
                    WireCodec.SHORT.map(mask -> new Wrapped(mask & 0xFFFF), wrapped -> (short) wrapped.value()),
                    new Wrapped(value & 0xFFFF));
        }
        StreamCodec<FriendlyByteBuf, Wrapped> vanilla = StreamCodec.of(
                (buf, wrapped) -> buf.writeVarInt(wrapped.value()), buf -> new Wrapped(buf.readVarInt()));
        WireCodec<Wrapped> wire = WireCodec.of(
                (buf, wrapped) -> buf.writeVarInt(wrapped.value()), buf -> new Wrapped(buf.readVarInt()));
        sameAsVanilla(vanilla, wire, new Wrapped(300));
    }

    /** An enum by ordinal, refusing ordinals outside it with a {@link DecoderException}, as the messages did. */
    private static <E extends Enum<E>> StreamCodec<ByteBuf, E> vanillaEnum(Class<E> type) {
        E[] values = type.getEnumConstants();
        return ByteBufCodecs.VAR_INT.map(ordinal -> {
            if (ordinal < 0 || ordinal >= values.length) {
                throw new DecoderException(type.getSimpleName() + " ordinal out of range: " + ordinal);
            }
            return values[ordinal];
        }, Enum::ordinal);
    }

    private String randomText(int length) {
        StringBuilder text = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            text.append(ALPHABET.charAt(this.random.nextInt(ALPHABET.length())));
        }
        return text.toString();
    }

    private record Wrapped(int value) {
    }
}
