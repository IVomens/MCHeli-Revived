package com.ivomens.mcheli.api.vehicle.data;

import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * How a vehicle data value travels from the server to clients ({@link VehicleDataKey#syncCodec()}). It writes
 * to and reads from a {@link FriendlyByteBuf}, so the same codec works on every Minecraft version MCHeli
 * supports. Build one from the constants and factories here:
 *
 * <pre>{@code
 * public static final VehicleDataKey<Integer> KILLS = VehicleDataKey.of(id("kills"), Codec.INT, SyncCodec.VAR_INT, 0);
 *
 * record Callsign(String name, int number) {}
 * public static final SyncCodec<Callsign> CALLSIGN = SyncCodec.composite(
 *         SyncCodec.utf(32), Callsign::name,
 *         SyncCodec.VAR_INT, Callsign::number,
 *         Callsign::new);
 * }</pre>
 *
 * <p>The constants and factories write the same bytes as their vanilla counterparts ({@code ByteBufCodecs} of
 * the same name, {@code UUIDUtil.STREAM_CODEC}, {@code BlockPos.STREAM_CODEC}, {@code ResourceLocation.STREAM_CODEC}
 * where the Minecraft version has them): VarInts, length-prefixed UTF-8, a VarInt count before a list, a flag
 * before an optional value. For a layout of your own, {@link #of} takes an encoder and a decoder.
 *
 * <p>Strings and lists have a bound: the encoder refuses to write more and the decoder refuses to read more,
 * with an unchecked exception, so a client never allocates more than the bound for a value. A value that
 * fails to encode is not synced, and one that fails to decode is ignored; both are logged.
 *
 * <p>The buffer carries no registry access, so registry-bound values (items, for example) are sent by id.
 *
 * <p><b>Side and thread.</b> Encoded on the server thread, decoded on the client thread. The codecs here are
 * immutable and may be shared between threads; codecs you write should be too.
 *
 * <p><b>Stability.</b> Since API 1.1. Addons may implement it; a minor version may add constants, factories
 * and default methods.
 *
 * @param <T> the type of the value
 */
public interface SyncCodec<T> {

    /** {@code true} or {@code false} in one byte. */
    SyncCodec<Boolean> BOOL = SyncPrimitives.Bool.INSTANCE;
    /** One byte. */
    SyncCodec<Byte> BYTE = SyncPrimitives.Int8.INSTANCE;
    /** Two bytes, big-endian. */
    SyncCodec<Short> SHORT = SyncPrimitives.Int16.INSTANCE;
    /** Four bytes, big-endian. */
    SyncCodec<Integer> INT = SyncPrimitives.Int32.INSTANCE;
    /** 1 to 5 bytes, small non-negative values being shortest; the usual choice for counts and ids. */
    SyncCodec<Integer> VAR_INT = SyncPrimitives.VarInt.INSTANCE;
    /** Eight bytes, big-endian. */
    SyncCodec<Long> LONG = SyncPrimitives.Int64.INSTANCE;
    /** 1 to 10 bytes, small non-negative values being shortest. */
    SyncCodec<Long> VAR_LONG = SyncPrimitives.VarLong.INSTANCE;
    /** Four bytes. */
    SyncCodec<Float> FLOAT = SyncPrimitives.Float32.INSTANCE;
    /** Eight bytes. */
    SyncCodec<Double> DOUBLE = SyncPrimitives.Float64.INSTANCE;
    /** A string of at most 32767 characters; prefer {@link #utf(int)} with the bound the value needs. */
    SyncCodec<String> STRING_UTF8 = utf(Short.MAX_VALUE);
    /** Two longs, most significant first. */
    SyncCodec<UUID> UUID = SyncValues.Uuid.INSTANCE;
    /** A block position packed into one long. */
    SyncCodec<BlockPos> BLOCK_POS = SyncValues.Pos.INSTANCE;
    /** {@code namespace:path} as a string; an invalid id fails decoding. */
    SyncCodec<ResourceLocation> ID = SyncValues.Id.INSTANCE;
    /** A position or vector as three doubles. */
    SyncCodec<Vec3> VEC3 = SyncValues.Vector.INSTANCE;

    /** Writes the value; throws an unchecked exception when it cannot. */
    void encode(FriendlyByteBuf buf, T value);

    /** Reads a value written by {@link #encode}; throws an unchecked exception when the bytes are not one. */
    T decode(FriendlyByteBuf buf);

    /**
     * This codec seen as another type, with the same bytes: {@code to} turns a decoded value into it,
     * {@code from} turns it back before encoding.
     */
    default <O> SyncCodec<O> map(Function<? super T, ? extends O> to, Function<? super O, ? extends T> from) {
        return new SyncValues.Mapped<>(this, to, from);
    }

    /** A codec from an encoder and a decoder, for a layout of your own. */
    static <T> SyncCodec<T> of(BiConsumer<FriendlyByteBuf, T> encoder, Function<FriendlyByteBuf, T> decoder) {
        return new SyncValues.Custom<>(encoder, decoder);
    }

    /** A UTF-8 string of at most {@code maxLength} characters, after its length in bytes as a VarInt. */
    static SyncCodec<String> utf(int maxLength) {
        return new SyncValues.Utf8(maxLength);
    }

    /** A list of at most {@code maxSize} elements, after their count as a VarInt; the decoded list is immutable. */
    static <T> SyncCodec<List<T>> list(SyncCodec<T> element, int maxSize) {
        return new SyncContainers.ListOf<>(element, maxSize);
    }

    /** A value that may be absent, after a flag that says whether it is there. */
    static <T> SyncCodec<Optional<T>> optional(SyncCodec<T> value) {
        return new SyncContainers.OptionalOf<>(value);
    }

    /** An enum constant as its ordinal in a VarInt; an ordinal outside the enum fails decoding. */
    static <E extends Enum<E>> SyncCodec<E> enumOf(Class<E> type) {
        return new SyncContainers.EnumOf<>(type);
    }

    /** A record of one field. */
    static <T, F1> SyncCodec<T> composite(SyncCodec<F1> codec1, Function<T, F1> getter1, Function<F1, T> factory) {
        return new SyncComposites.Of1<>(codec1, getter1, factory);
    }

    /** A record of two fields, written in order. */
    static <T, F1, F2> SyncCodec<T> composite(SyncCodec<F1> codec1, Function<T, F1> getter1,
                                              SyncCodec<F2> codec2, Function<T, F2> getter2,
                                              BiFunction<F1, F2, T> factory) {
        return new SyncComposites.Of2<>(codec1, getter1, codec2, getter2, factory);
    }

    /** A record of three fields, written in order. */
    static <T, F1, F2, F3> SyncCodec<T> composite(SyncCodec<F1> codec1, Function<T, F1> getter1,
                                                  SyncCodec<F2> codec2, Function<T, F2> getter2,
                                                  SyncCodec<F3> codec3, Function<T, F3> getter3,
                                                  Function3<F1, F2, F3, T> factory) {
        return new SyncComposites.Of3<>(codec1, getter1, codec2, getter2, codec3, getter3, factory);
    }

    /** A record of four fields, written in order; a larger record nests a composite as one of its fields. */
    static <T, F1, F2, F3, F4> SyncCodec<T> composite(SyncCodec<F1> codec1, Function<T, F1> getter1,
                                                      SyncCodec<F2> codec2, Function<T, F2> getter2,
                                                      SyncCodec<F3> codec3, Function<T, F3> getter3,
                                                      SyncCodec<F4> codec4, Function<T, F4> getter4,
                                                      Function4<F1, F2, F3, F4, T> factory) {
        return new SyncComposites.Of4<>(codec1, getter1, codec2, getter2, codec3, getter3, codec4, getter4,
                factory);
    }

    /** Builds a record of three fields, for the three-field {@code composite}. */
    @FunctionalInterface
    interface Function3<F1, F2, F3, T> {

        T apply(F1 field1, F2 field2, F3 field3);
    }

    /** Builds a record of four fields, for the four-field {@code composite}. */
    @FunctionalInterface
    interface Function4<F1, F2, F3, F4, T> {

        T apply(F1 field1, F2 field2, F3 field3, F4 field4);
    }
}
