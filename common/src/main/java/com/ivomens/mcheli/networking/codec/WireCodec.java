package com.ivomens.mcheli.networking.codec;

import com.ivomens.mcheli.api.vehicle.data.SyncCodec;
import com.ivomens.mcheli.compat.WireCodecs;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

/**
 * How a value travels in a network message. It reads and writes a {@link FriendlyByteBuf}, which every
 * supported Minecraft version has, and writes exactly the bytes vanilla's {@code StreamCodec} and
 * {@code ByteBufCodecs} counterparts write: the same VarInts, the same length-prefixed UTF-8 strings, the
 * same counts before lists and the same presence flag before optional values. The constants and factories
 * carry the names of those counterparts, so a {@code StreamCodec} declaration converts by renaming
 * (docs/PORT_1_20_1.md, "WireCodec").
 * <p>
 * Every string, list and byte array has an explicit bound: the encoder refuses to write more and the
 * decoder refuses to read more, so a peer cannot make the receiver allocate more than the bound.
 * <p>
 * Codecs are immutable and stateless and may be shared between threads.
 * <p>
 * Every {@code WireCodec} is also the public API's {@link SyncCodec}, the codec addons give their synced
 * vehicle data: one interface for both, and the constants of the same name write the same bytes
 * ({@code SyncCodecBytesTest}). The API's own primitives are separate classes only because the API cannot
 * depend on this module.
 *
 * @param <T> the type of the value
 */
public interface WireCodec<T> extends SyncCodec<T> {

    /** A 32-bit integer in 1 to 5 bytes, small non-negative values being shortest. */
    OfInt VAR_INT = PrimitiveCodecs.VarIntCodec.INSTANCE;
    /** A 32-bit integer in 4 bytes, big-endian. */
    OfInt INT = PrimitiveCodecs.IntCodec.INSTANCE;
    /** A 64-bit integer in 1 to 10 bytes. */
    WireCodec<Long> VAR_LONG = PrimitiveCodecs.VarLongCodec.INSTANCE;
    WireCodec<Boolean> BOOL = PrimitiveCodecs.BoolCodec.INSTANCE;
    WireCodec<Byte> BYTE = PrimitiveCodecs.ByteCodec.INSTANCE;
    WireCodec<Short> SHORT = PrimitiveCodecs.ShortCodec.INSTANCE;
    WireCodec<Float> FLOAT = PrimitiveCodecs.FloatCodec.INSTANCE;
    WireCodec<Double> DOUBLE = PrimitiveCodecs.DoubleCodec.INSTANCE;
    /** A string of at most 32767 characters, like {@code ByteBufCodecs.STRING_UTF8}. */
    WireCodec<String> STRING_UTF8 = utf(Short.MAX_VALUE);
    /** Two longs, most significant first, like {@code UUIDUtil.STREAM_CODEC}. */
    WireCodec<UUID> UUID = ValueCodecs.UuidCodec.INSTANCE;
    /** A packed long, like {@code BlockPos.STREAM_CODEC}. */
    WireCodec<BlockPos> BLOCK_POS = ValueCodecs.BlockPosCodec.INSTANCE;
    /** {@code namespace:path} as a string, like {@code ResourceLocation.STREAM_CODEC}. */
    WireCodec<ResourceLocation> ID = ValueCodecs.IdCodec.INSTANCE;
    /** A position as three doubles. */
    WireCodec<Vec3> VEC3 = ValueCodecs.Vec3Codec.INSTANCE;
    /**
     * A chat component from a trusted source (the server), styles and all, as the running version's vanilla
     * writes one ({@code compat.WireCodecs}: NBT on 1.21.1, JSON on 1.20.1).
     */
    WireCodec<Component> COMPONENT = of(WireCodecs::writeComponent, WireCodecs::readComponent);

    @Override
    void encode(FriendlyByteBuf buf, T value);

    @Override
    T decode(FriendlyByteBuf buf);

    /** This codec seen as another type: {@code to} turns a decoded value into it, {@code from} turns it back. */
    @Override
    default <O> WireCodec<O> map(Function<? super T, ? extends O> to, Function<? super O, ? extends T> from) {
        return new ValueCodecs.Mapped<>(this, to, from);
    }

    /**
     * A codec of an {@code int}. Its {@code encodeInt} and {@code decodeInt} skip the {@link Integer}; use them
     * in hand-written codecs and through {@link #mapInt} for values that are an int on the wire.
     */
    interface OfInt extends WireCodec<Integer> {

        void encodeInt(FriendlyByteBuf buf, int value);

        int decodeInt(FriendlyByteBuf buf);

        @Override
        default void encode(FriendlyByteBuf buf, Integer value) {
            encodeInt(buf, value);
        }

        @Override
        default Integer decode(FriendlyByteBuf buf) {
            return decodeInt(buf);
        }

        /** Like {@link #map}, without boxing the int. */
        default <O> WireCodec<O> mapInt(IntFunction<? extends O> to, ToIntFunction<? super O> from) {
            return new PrimitiveCodecs.MappedInt<>(this, to, from);
        }
    }

    /**
     * How many bytes {@link #VAR_INT} writes for {@code value}, 1 to 5, like vanilla's {@code VarInt.getByteSize}
     * (1.21) and {@code FriendlyByteBuf.getVarIntSize} (1.20.1), neither of which every version has.
     */
    static int varIntSize(int value) {
        for (int bytes = 1; bytes < PrimitiveCodecs.VAR_INT_MAX_BYTES; bytes++) {
            if ((value & -1 << bytes * PrimitiveCodecs.VAR_INT_BITS_PER_BYTE) == 0) {
                return bytes;
            }
        }
        return PrimitiveCodecs.VAR_INT_MAX_BYTES;
    }

    /** A codec from an encoder and a decoder, for values with a hand-written layout. */
    static <T> WireCodec<T> of(BiConsumer<FriendlyByteBuf, T> encoder, Function<FriendlyByteBuf, T> decoder) {
        return new ValueCodecs.Custom<>(encoder, decoder);
    }

    /**
     * A codec that writes nothing and always decodes {@code value}; encoding anything not equal to it
     * fails, like {@code StreamCodec.unit}.
     */
    static <T> WireCodec<T> unit(T value) {
        return new ValueCodecs.Unit<>(value);
    }

    /** A UTF-8 string of at most {@code maxLength} characters, like {@code ByteBufCodecs.stringUtf8}. */
    static WireCodec<String> utf(int maxLength) {
        return new ValueCodecs.Utf8Codec(maxLength);
    }

    /** A byte array of at most {@code maxBytes} bytes, like {@code ByteBufCodecs.byteArray}. */
    static WireCodec<byte[]> bytes(int maxBytes) {
        return new ValueCodecs.ByteArrayCodec(maxBytes);
    }

    /**
     * A list of at most {@code maxSize} elements, like {@code ByteBufCodecs.collection}; the decoded list
     * is immutable.
     */
    static <T> WireCodec<List<T>> list(WireCodec<T> element, int maxSize) {
        return new ContainerCodecs.ListCodec<>(element, maxSize);
    }

    /** A value that may be absent, after a presence flag, like {@code ByteBufCodecs.optional}. */
    static <T> WireCodec<Optional<T>> optional(WireCodec<T> value) {
        return new ContainerCodecs.OptionalCodec<>(value);
    }

    /** An enum constant sent as its ordinal in a VarInt; an ordinal outside the enum fails decoding. */
    static <E extends Enum<E>> WireCodec<E> enumOf(Class<E> type) {
        return new ContainerCodecs.EnumCodec<>(type);
    }

    /** A record of one field, like {@code StreamCodec.composite}. */
    static <T, F1> WireCodec<T> composite(WireCodec<F1> codec1, Function<T, F1> getter1,
                                          Function<F1, T> factory) {
        return new Composites.Of1<>(codec1, getter1, factory);
    }

    /** A record of two fields, written in order, like {@code StreamCodec.composite}. */
    static <T, F1, F2> WireCodec<T> composite(WireCodec<F1> codec1, Function<T, F1> getter1,
                                              WireCodec<F2> codec2, Function<T, F2> getter2,
                                              BiFunction<F1, F2, T> factory) {
        return new Composites.Of2<>(codec1, getter1, codec2, getter2, factory);
    }

    /** A record of three fields, written in order, like {@code StreamCodec.composite}. */
    static <T, F1, F2, F3> WireCodec<T> composite(WireCodec<F1> codec1, Function<T, F1> getter1,
                                                  WireCodec<F2> codec2, Function<T, F2> getter2,
                                                  WireCodec<F3> codec3, Function<T, F3> getter3,
                                                  Function3<F1, F2, F3, T> factory) {
        return new Composites.Of3<>(codec1, getter1, codec2, getter2, codec3, getter3, factory);
    }

    /** A record of four fields, written in order, like {@code StreamCodec.composite}. */
    static <T, F1, F2, F3, F4> WireCodec<T> composite(WireCodec<F1> codec1, Function<T, F1> getter1,
                                                      WireCodec<F2> codec2, Function<T, F2> getter2,
                                                      WireCodec<F3> codec3, Function<T, F3> getter3,
                                                      WireCodec<F4> codec4, Function<T, F4> getter4,
                                                      Function4<F1, F2, F3, F4, T> factory) {
        return new Composites.Of4<>(codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4, factory);
    }

    /** A record of five fields, written in order, like {@code StreamCodec.composite}. */
    static <T, F1, F2, F3, F4, F5> WireCodec<T> composite(WireCodec<F1> codec1, Function<T, F1> getter1,
                                                          WireCodec<F2> codec2, Function<T, F2> getter2,
                                                          WireCodec<F3> codec3, Function<T, F3> getter3,
                                                          WireCodec<F4> codec4, Function<T, F4> getter4,
                                                          WireCodec<F5> codec5, Function<T, F5> getter5,
                                                          Function5<F1, F2, F3, F4, F5, T> factory) {
        return new Composites.Of5<>(codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
                codec5, getter5, factory);
    }

    /** A record of six fields, written in order, like {@code StreamCodec.composite}. */
    static <T, F1, F2, F3, F4, F5, F6> WireCodec<T> composite(WireCodec<F1> codec1, Function<T, F1> getter1,
                                                              WireCodec<F2> codec2, Function<T, F2> getter2,
                                                              WireCodec<F3> codec3, Function<T, F3> getter3,
                                                              WireCodec<F4> codec4, Function<T, F4> getter4,
                                                              WireCodec<F5> codec5, Function<T, F5> getter5,
                                                              WireCodec<F6> codec6, Function<T, F6> getter6,
                                                              Function6<F1, F2, F3, F4, F5, F6, T> factory) {
        return new Composites.Of6<>(codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
                codec5, getter5, codec6, getter6, factory);
    }
}
