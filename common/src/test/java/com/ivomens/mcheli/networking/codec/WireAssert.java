package com.ivomens.mcheli.networking.codec;

import com.ivomens.mcheli.test.VanillaCodec;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.FriendlyByteBuf;

import java.util.Objects;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Compares a {@link WireCodec} with the vanilla codec it stands in for ({@code test.compat.VanillaCodecs}). */
final class WireAssert {

    private WireAssert() {
    }

    static FriendlyByteBuf buffer() {
        return new FriendlyByteBuf(Unpooled.buffer());
    }

    static FriendlyByteBuf buffer(byte[] bytes) {
        return new FriendlyByteBuf(Unpooled.wrappedBuffer(bytes));
    }

    static <T> byte[] encode(WireCodec<T> codec, T value) {
        FriendlyByteBuf buf = buffer();
        codec.encode(buf, value);
        return ByteBufUtil.getBytes(buf);
    }

    static <T> byte[] encode(VanillaCodec<T> codec, T value) {
        FriendlyByteBuf buf = buffer();
        codec.encode(buf, value);
        return ByteBufUtil.getBytes(buf);
    }

    /**
     * Both codecs write the same bytes for {@code value}, each decodes the other's bytes to the same value,
     * using them all up, and that value is {@code value} again.
     */
    static <T> void sameAsVanilla(VanillaCodec<T> vanilla, WireCodec<T> wire, T value) {
        byte[] bytes = sameBytes(vanilla, wire, value);
        T decoded = sameDecoding(vanilla, wire, bytes);
        assertTrue(Objects.deepEquals(value, decoded), () -> "round trip of " + value + " gave " + decoded);
    }

    /** Like {@link #sameAsVanilla} for values that do not come back as they were, such as malformed text. */
    static <T> void sameBytesAndDecoding(VanillaCodec<T> vanilla, WireCodec<T> wire,
                                         T value) {
        sameDecoding(vanilla, wire, sameBytes(vanilla, wire, value));
    }

    private static <T> byte[] sameBytes(VanillaCodec<T> vanilla, WireCodec<T> wire,
                                        T value) {
        byte[] expected = encode(vanilla, value);
        byte[] actual = encode(wire, value);
        assertArrayEquals(expected, actual, () -> "bytes of " + value);
        return expected;
    }

    private static <T> T sameDecoding(VanillaCodec<T> vanilla, WireCodec<T> wire,
                                      byte[] bytes) {
        FriendlyByteBuf forVanilla = buffer(bytes);
        T byVanilla = vanilla.decode(forVanilla);
        FriendlyByteBuf forWire = buffer(bytes);
        T byWire = wire.decode(forWire);
        assertTrue(Objects.deepEquals(byVanilla, byWire), () -> "vanilla decoded " + byVanilla + ", wire " + byWire);
        assertEquals(0, forVanilla.readableBytes());
        assertEquals(0, forWire.readableBytes());
        return byWire;
    }

    /** Both codecs decode the bytes {@code wire} writes for {@code value} to the same value, using them all up. */
    static <T> void bothDecodeTheWireBytes(VanillaCodec<T> vanilla, WireCodec<T> wire, T value) {
        sameDecoding(vanilla, wire, encode(wire, value));
    }

    /** Both codecs refuse to encode {@code value}. */
    static <T> void bothRefuseToEncode(VanillaCodec<T> vanilla, WireCodec<T> wire,
                                       T value) {
        Class<? extends Exception> vanillaFailure = failure(() -> encode(vanilla, value));
        Class<? extends Exception> wireFailure = failure(() -> encode(wire, value));
        assertEquals(vanillaFailure, wireFailure, () -> "encoding " + value);
    }

    /** Both codecs refuse to decode {@code bytes}, with the same exception where vanilla's is a Netty one. */
    static <T> void bothRefuseToDecode(VanillaCodec<T> vanilla, WireCodec<T> wire,
                                       byte[] bytes) {
        Class<? extends Exception> vanillaFailure = failure(() -> vanilla.decode(buffer(bytes)));
        Class<? extends Exception> wireFailure = failure(() -> wire.decode(buffer(bytes)));
        if (DecoderException.class.isAssignableFrom(vanillaFailure)) {
            assertEquals(vanillaFailure, wireFailure);
        }
    }

    private static Class<? extends Exception> failure(Runnable action) {
        return assertThrows(RuntimeException.class, action::run).getClass();
    }
}
