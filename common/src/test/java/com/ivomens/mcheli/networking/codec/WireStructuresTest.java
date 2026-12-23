package com.ivomens.mcheli.networking.codec;

import com.ivomens.mcheli.test.VanillaCodec;
import com.ivomens.mcheli.test.compat.VanillaCodecs;
import com.ivomens.mcheli.util.Ids;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import java.util.UUID;

import static com.ivomens.mcheli.networking.codec.WireAssert.bothDecodeTheWireBytes;
import static com.ivomens.mcheli.networking.codec.WireAssert.bothRefuseToDecode;
import static com.ivomens.mcheli.networking.codec.WireAssert.bothRefuseToEncode;
import static com.ivomens.mcheli.networking.codec.WireAssert.encode;
import static com.ivomens.mcheli.networking.codec.WireAssert.sameAsVanilla;
import static com.ivomens.mcheli.networking.codec.WireAssert.sameBytesAndDecoding;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * Strings, byte arrays, lists, optional values, enums, ids and mapped codecs against vanilla's ({@link VanillaCodecs}).
 */
class WireStructuresTest {

    private static final int SAMPLES = 2000;
    /** Characters of every UTF-8 length, an unpaired surrogate of each kind and a pair. */
    private static final String ALPHABET = "aZ09 _:/\u00e9\u00ff\u0100\u07ff\u0800\u4e2d\uffff\ud83d\ude80\ud800\udfff";

    private final Random random = new Random(1217L);

    private enum Kind { FIRST, SECOND, THIRD }

    @Test
    void stringsUpToTheirBound() {
        for (int max : new int[]{0, 1, 16, 255, Short.MAX_VALUE}) {
            VanillaCodec<String> vanilla = VanillaCodecs.stringUtf8(max);
            WireCodec<String> wire = WireCodec.utf(max);
            sameAsVanilla(vanilla, wire, "");
            sameAsVanilla(vanilla, wire, "x".repeat(max));
            sameAsVanilla(vanilla, wire, "\u4e2d".repeat(max));
            bothRefuseToEncode(vanilla, wire, "x".repeat(max + 1));
            byte[] tooLong = encode(WireCodec.utf(max + 1), "x".repeat(max + 1));
            bothRefuseToDecode(vanilla, wire, tooLong);
        }
        sameAsVanilla(VanillaCodecs.STRING_UTF8, WireCodec.STRING_UTF8, "\ud83d\ude80".repeat(Short.MAX_VALUE / 2));
        bothRefuseToDecode(VanillaCodecs.STRING_UTF8, WireCodec.STRING_UTF8, new byte[]{5, 'a', 'b'});
    }

    @Test
    void randomStringsIncludingMalformedOnes() {
        for (int i = 0; i < SAMPLES; i++) {
            int max = 1 + this.random.nextInt(64);
            String text = randomText(this.random.nextInt(max + 1));
            if (text.length() > max) {
                continue;
            }
            sameTextBytes(VanillaCodecs.stringUtf8(max), WireCodec.utf(max), text);
        }
        String[] malformed = {"\ud800", "\udfff", "\ud800a", "\ud800\u00e9", "\ud800\ud800\udc00", "a\ud83d"};
        for (String text : malformed) {
            sameTextBytes(VanillaCodecs.STRING_UTF8, WireCodec.STRING_UTF8, text);
        }
    }

    /**
     * The mod writes Netty's UTF-8 on every version, 1.21.1's vanilla bytes; so does vanilla wherever it encodes the
     * text as Netty does, which every version does for well-formed text. Where it does not (1.20.1 and unpaired
     * surrogates, {@link VanillaCodecs#writesUnpairedSurrogatesLikeNetty}), vanilla still reads the mod's bytes as the
     * mod does.
     */
    private static void sameTextBytes(VanillaCodec<String> vanilla, WireCodec<String> wire, String text) {
        // Netty's own encoder runs on its own buffers only; on a FriendlyByteBuf it falls back to the JDK's
        ByteBuf netty = Unpooled.buffer();
        new FriendlyByteBuf(netty).writeVarInt(ByteBufUtil.utf8Bytes(text));
        ByteBufUtil.writeUtf8(netty, text);
        assertArrayEquals(ByteBufUtil.getBytes(netty), encode(wire, text), () -> "Netty's bytes of " + text);
        // a surrogate pair is one code point above U+FFFF; an unpaired surrogate stays a code point of its own
        boolean wellFormed = text.codePoints()
                .noneMatch(point -> point >= Character.MIN_SURROGATE && point <= Character.MAX_SURROGATE);
        if (wellFormed || VanillaCodecs.writesUnpairedSurrogatesLikeNetty()) {
            sameBytesAndDecoding(vanilla, wire, text);
        } else {
            bothDecodeTheWireBytes(vanilla, wire, text);
        }
    }

    @Test
    void byteArrays() {
        for (int max : new int[]{0, 1, 300, 32768}) {
            for (int length : new int[]{0, max / 2, max}) {
                byte[] value = new byte[length];
                this.random.nextBytes(value);
                sameAsVanilla(VanillaCodecs.byteArray(max), WireCodec.bytes(max), value);
            }
            bothRefuseToEncode(VanillaCodecs.byteArray(max), WireCodec.bytes(max), new byte[max + 1]);
            byte[] tooLong = encode(WireCodec.bytes(max + 1), new byte[max + 1]);
            bothRefuseToDecode(VanillaCodecs.byteArray(max), WireCodec.bytes(max), tooLong);
        }
    }

    @Test
    void listsUpToTheirBound() {
        WireCodec<List<Integer>> wire = WireCodec.list(WireCodec.VAR_INT, 64);
        VanillaCodec<List<Integer>> vanilla = VanillaCodecs.list(VanillaCodecs.VAR_INT, 64);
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
        sameAsVanilla(VanillaCodecs.list(VanillaCodecs.list(VanillaCodecs.stringUtf8(8), 3), 3),
                WireCodec.list(WireCodec.list(WireCodec.utf(8), 3), 3),
                List.of(List.of("a", "bc"), List.of(), List.of("d")));
    }

    @Test
    void optionalValues() {
        VanillaCodec<Optional<UUID>> vanilla = VanillaCodecs.optional(VanillaCodecs.UUID);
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
            sameAsVanilla(VanillaCodecs.ID, WireCodec.ID, Ids.parse(id));
        }
        bothRefuseToDecode(VanillaCodecs.ID, WireCodec.ID, encode(WireCodec.STRING_UTF8, "Bad:Id"));
        bothRefuseToDecode(VanillaCodecs.ID, WireCodec.ID, encode(WireCodec.STRING_UTF8, "a:b c"));
    }

    @Test
    void unitMapAndHandWritten() {
        sameAsVanilla(VanillaCodecs.unit("only"), WireCodec.unit("only"), "only");
        bothRefuseToEncode(VanillaCodecs.unit("only"), WireCodec.unit("only"), "other");
        for (int value : new int[]{0, -1, 1000, Integer.MIN_VALUE}) {
            sameAsVanilla(VanillaCodecs.map(VanillaCodecs.VAR_INT, Wrapped::new, Wrapped::value),
                    WireCodec.VAR_INT.mapInt(Wrapped::new, Wrapped::value), new Wrapped(value));
            sameAsVanilla(
                    VanillaCodecs.map(VanillaCodecs.SHORT, mask -> new Wrapped(mask & 0xFFFF),
                            wrapped -> (short) wrapped.value()),
                    WireCodec.SHORT.map(mask -> new Wrapped(mask & 0xFFFF), wrapped -> (short) wrapped.value()),
                    new Wrapped(value & 0xFFFF));
        }
        VanillaCodec<Wrapped> vanilla = VanillaCodecs.of(
                (buf, wrapped) -> buf.writeVarInt(wrapped.value()), buf -> new Wrapped(buf.readVarInt()));
        WireCodec<Wrapped> wire = WireCodec.of(
                (buf, wrapped) -> buf.writeVarInt(wrapped.value()), buf -> new Wrapped(buf.readVarInt()));
        sameAsVanilla(vanilla, wire, new Wrapped(300));
    }

    /** An enum by ordinal, refusing ordinals outside it with a {@link DecoderException}, as the messages did. */
    private static <E extends Enum<E>> VanillaCodec<E> vanillaEnum(Class<E> type) {
        E[] values = type.getEnumConstants();
        return VanillaCodecs.map(VanillaCodecs.VAR_INT, ordinal -> {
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
