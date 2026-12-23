package com.ivomens.mcheli.test.compat;

import com.ivomens.mcheli.test.VanillaCodec;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.VarInt;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * Vanilla's codecs, the references of the wire tests ({@code WireCodec}, {@code SyncCodec} and the vehicle data
 * message against what vanilla writes).
 *
 * <p>Minecraft 1.21.1: vanilla's own {@link StreamCodec}s and {@link ByteBufCodecs} factories, combined with
 * {@code StreamCodec.composite}, {@code map}, {@code apply(ByteBufCodecs.list(...))} and {@code StreamCodec.unit}
 * exactly as the messages were declared before they moved to {@code WireCodec}. A codec of this class only combines
 * with codecs of this class. Message buffers are {@link RegistryFriendlyByteBuf}s, as the payload transport hands
 * them.
 */
public final class VanillaCodecs {

    public static final VanillaCodec<Boolean> BOOL = wrap(ByteBufCodecs.BOOL);
    public static final VanillaCodec<Byte> BYTE = wrap(ByteBufCodecs.BYTE);
    public static final VanillaCodec<Short> SHORT = wrap(ByteBufCodecs.SHORT);
    public static final VanillaCodec<Integer> INT = wrap(ByteBufCodecs.INT);
    public static final VanillaCodec<Integer> VAR_INT = wrap(ByteBufCodecs.VAR_INT);
    public static final VanillaCodec<Long> VAR_LONG = wrap(ByteBufCodecs.VAR_LONG);
    public static final VanillaCodec<Float> FLOAT = wrap(ByteBufCodecs.FLOAT);
    public static final VanillaCodec<Double> DOUBLE = wrap(ByteBufCodecs.DOUBLE);
    public static final VanillaCodec<String> STRING_UTF8 = wrap(ByteBufCodecs.STRING_UTF8);
    public static final VanillaCodec<UUID> UUID = wrap(UUIDUtil.STREAM_CODEC);
    public static final VanillaCodec<BlockPos> BLOCK_POS = wrap(BlockPos.STREAM_CODEC);
    public static final VanillaCodec<ResourceLocation> ID = wrap(ResourceLocation.STREAM_CODEC);

    private VanillaCodecs() {
    }

    /** The bytes vanilla's VarInt of {@code value} takes. */
    public static int varIntSize(int value) {
        return VarInt.getByteSize(value);
    }

    /**
     * Whether vanilla's strings encode unpaired surrogates as Netty's {@code ByteBufUtil.writeUtf8} does, as the mod's
     * codecs do on every version. 1.21.1's {@code Utf8String} writes with Netty: yes.
     */
    public static boolean writesUnpairedSurrogatesLikeNetty() {
        return true;
    }

    /** A message buffer over {@code bytes}, of the kind the payload transport hands the message codecs. */
    public static FriendlyByteBuf buffer(ByteBuf bytes) {
        return new RegistryFriendlyByteBuf(bytes, RegistryAccess.EMPTY);
    }

    /** A string of at most {@code maxLength} characters. */
    public static VanillaCodec<String> stringUtf8(int maxLength) {
        return wrap(ByteBufCodecs.stringUtf8(maxLength));
    }

    /** A byte array of at most {@code maxBytes}. */
    public static VanillaCodec<byte[]> byteArray(int maxBytes) {
        return wrap(ByteBufCodecs.byteArray(maxBytes));
    }

    /** A list of at most {@code maxSize} elements, decoded into an {@code ArrayList}. */
    public static <T> VanillaCodec<List<T>> list(VanillaCodec<T> element, int maxSize) {
        return wrap(stream(element).apply(ByteBufCodecs.list(maxSize)));
    }

    /** An optional value behind a presence flag. */
    public static <T> VanillaCodec<Optional<T>> optional(VanillaCodec<T> value) {
        return wrap(ByteBufCodecs.optional(stream(value)));
    }

    /** {@code codec} seen as another type. */
    public static <A, B> VanillaCodec<B> map(VanillaCodec<A> codec, Function<A, B> to, Function<B, A> from) {
        return wrap(stream(codec).map(to, from));
    }

    /** A hand-written layout. */
    public static <T> VanillaCodec<T> of(BiConsumer<FriendlyByteBuf, T> encoder,
                                         Function<FriendlyByteBuf, T> decoder) {
        return wrap(StreamCodec.of(encoder::accept, decoder::apply));
    }

    /** Nothing on the wire, always {@code value}; refuses to encode anything else. */
    public static <T> VanillaCodec<T> unit(T value) {
        return wrap(StreamCodec.unit(value));
    }

    public static <T, F1> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                    Function<F1, T> factory) {
        return wrap(StreamCodec.composite(stream(codec1), getter1, factory));
    }

    public static <T, F1, F2> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                        VanillaCodec<F2> codec2, Function<T, F2> getter2,
                                                        BiFunction<F1, F2, T> factory) {
        return wrap(StreamCodec.composite(stream(codec1), getter1, stream(codec2), getter2, factory));
    }

    public static <T, F1, F2, F3> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                            VanillaCodec<F2> codec2, Function<T, F2> getter2,
                                                            VanillaCodec<F3> codec3, Function<T, F3> getter3,
                                                            Function3<F1, F2, F3, T> factory) {
        return wrap(StreamCodec.composite(stream(codec1), getter1, stream(codec2), getter2, stream(codec3), getter3,
                factory));
    }

    public static <T, F1, F2, F3, F4> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                                VanillaCodec<F2> codec2, Function<T, F2> getter2,
                                                                VanillaCodec<F3> codec3, Function<T, F3> getter3,
                                                                VanillaCodec<F4> codec4, Function<T, F4> getter4,
                                                                Function4<F1, F2, F3, F4, T> factory) {
        return wrap(StreamCodec.composite(stream(codec1), getter1, stream(codec2), getter2, stream(codec3), getter3,
                stream(codec4), getter4, factory));
    }

    public static <T, F1, F2, F3, F4, F5> VanillaCodec<T> composite(
            VanillaCodec<F1> codec1, Function<T, F1> getter1, VanillaCodec<F2> codec2, Function<T, F2> getter2,
            VanillaCodec<F3> codec3, Function<T, F3> getter3, VanillaCodec<F4> codec4, Function<T, F4> getter4,
            VanillaCodec<F5> codec5, Function<T, F5> getter5, Function5<F1, F2, F3, F4, F5, T> factory) {
        return wrap(StreamCodec.composite(stream(codec1), getter1, stream(codec2), getter2, stream(codec3), getter3,
                stream(codec4), getter4, stream(codec5), getter5, factory));
    }

    public static <T, F1, F2, F3, F4, F5, F6> VanillaCodec<T> composite(
            VanillaCodec<F1> codec1, Function<T, F1> getter1, VanillaCodec<F2> codec2, Function<T, F2> getter2,
            VanillaCodec<F3> codec3, Function<T, F3> getter3, VanillaCodec<F4> codec4, Function<T, F4> getter4,
            VanillaCodec<F5> codec5, Function<T, F5> getter5, VanillaCodec<F6> codec6, Function<T, F6> getter6,
            Function6<F1, F2, F3, F4, F5, F6, T> factory) {
        return wrap(StreamCodec.composite(stream(codec1), getter1, stream(codec2), getter2, stream(codec3), getter3,
                stream(codec4), getter4, stream(codec5), getter5, stream(codec6), getter6, factory));
    }

    @SuppressWarnings("unchecked")
    private static <T> VanillaCodec<T> wrap(StreamCodec<? super FriendlyByteBuf, T> codec) {
        // every vanilla codec here reads any ByteBuf, so it reads a FriendlyByteBuf
        return new Stream<>((StreamCodec<FriendlyByteBuf, T>) codec);
    }

    private static <T> StreamCodec<FriendlyByteBuf, T> stream(VanillaCodec<T> codec) {
        return ((Stream<T>) codec).codec();
    }

    private record Stream<T>(StreamCodec<FriendlyByteBuf, T> codec) implements VanillaCodec<T> {

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec.encode(buf, value);
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            return this.codec.decode(buf);
        }
    }
}
