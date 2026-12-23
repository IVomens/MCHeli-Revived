package com.ivomens.mcheli.test.compat;

import com.ivomens.mcheli.test.VanillaCodec;
import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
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
 * <p>Minecraft 1.20.1 has no {@code StreamCodec}: its packets write each value with {@link FriendlyByteBuf}'s own
 * methods, in field order, and these references do the same ({@code writeVarInt}, {@code writeUtf(text, max)} and
 * {@code readUtf(max)}, {@code readByteArray(max)}, {@code writeCollection}/{@code readCollection},
 * {@code writeOptional}/{@code readOptional}, {@code writeUUID}, {@code writeBlockPos}, {@code writeResourceLocation},
 * ...). So the tests prove that the mod's codecs write what 1.20.1's vanilla writes, as on 1.21.1 they prove it
 * against its {@code ByteBufCodecs}. Where 1.20.1's vanilla has no counterpart, the reference states 1.21.1's
 * contract over 1.20.1's writers, and says so: vanilla 1.20.1 bounds neither a written byte array nor a collection
 * (the bound and its {@code EncoderException}/{@code DecoderException} are {@code ByteBufCodecs}' of 1.21.1, which
 * the mod's protocol keeps on every version), and has no unit codec ({@code StreamCodec.unit}'s refusal is written
 * out). Message buffers are plain {@link FriendlyByteBuf}s, as 1.20.1's transport hands them.
 */
public final class VanillaCodecs {

    public static final VanillaCodec<Boolean> BOOL = of(FriendlyByteBuf::writeBoolean, FriendlyByteBuf::readBoolean);
    public static final VanillaCodec<Byte> BYTE = of((buf, value) -> buf.writeByte(value), FriendlyByteBuf::readByte);
    public static final VanillaCodec<Short> SHORT = of((buf, value) -> buf.writeShort(value),
            FriendlyByteBuf::readShort);
    public static final VanillaCodec<Integer> INT = of(FriendlyByteBuf::writeInt, FriendlyByteBuf::readInt);
    public static final VanillaCodec<Integer> VAR_INT = of(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    public static final VanillaCodec<Long> VAR_LONG = of(FriendlyByteBuf::writeVarLong, FriendlyByteBuf::readVarLong);
    public static final VanillaCodec<Float> FLOAT = of(FriendlyByteBuf::writeFloat, FriendlyByteBuf::readFloat);
    public static final VanillaCodec<Double> DOUBLE = of(FriendlyByteBuf::writeDouble, FriendlyByteBuf::readDouble);
    public static final VanillaCodec<String> STRING_UTF8 = of(FriendlyByteBuf::writeUtf, FriendlyByteBuf::readUtf);
    public static final VanillaCodec<UUID> UUID = of(FriendlyByteBuf::writeUUID, FriendlyByteBuf::readUUID);
    public static final VanillaCodec<BlockPos> BLOCK_POS = of(FriendlyByteBuf::writeBlockPos,
            FriendlyByteBuf::readBlockPos);
    public static final VanillaCodec<ResourceLocation> ID = of(FriendlyByteBuf::writeResourceLocation,
            FriendlyByteBuf::readResourceLocation);

    private VanillaCodecs() {
    }

    /** The bytes vanilla's VarInt of {@code value} takes. */
    public static int varIntSize(int value) {
        return FriendlyByteBuf.getVarIntSize(value);
    }

    /**
     * Whether vanilla's strings encode unpaired surrogates as Netty's {@code ByteBufUtil.writeUtf8} does, as the mod's
     * codecs do on every version. 1.20.1's {@code writeUtf} encodes with {@code String.getBytes}, which differs for a
     * high surrogate followed by another high surrogate (Netty replaces both, the JDK the first only): no.
     */
    public static boolean writesUnpairedSurrogatesLikeNetty() {
        return false;
    }

    /** A message buffer over {@code bytes}, of the kind the payload transport hands the message codecs. */
    public static FriendlyByteBuf buffer(ByteBuf bytes) {
        return new FriendlyByteBuf(bytes);
    }

    /** A string of at most {@code maxLength} characters. */
    public static VanillaCodec<String> stringUtf8(int maxLength) {
        return of((buf, text) -> buf.writeUtf(text, maxLength), buf -> buf.readUtf(maxLength));
    }

    /** A byte array of at most {@code maxBytes}: vanilla's reader, and its writer behind 1.21.1's bound. */
    public static VanillaCodec<byte[]> byteArray(int maxBytes) {
        return of((buf, bytes) -> {
            if (bytes.length > maxBytes) {
                throw new EncoderException("ByteArray with size " + bytes.length + " is bigger than allowed "
                        + maxBytes);
            }
            buf.writeByteArray(bytes);
        }, buf -> buf.readByteArray(maxBytes));
    }

    /**
     * A list of at most {@code maxSize} elements, decoded into an {@code ArrayList}: vanilla's
     * {@code writeCollection} and {@code readCollection}, behind 1.21.1's bound on the count.
     */
    public static <T> VanillaCodec<List<T>> list(VanillaCodec<T> element, int maxSize) {
        return of((buf, list) -> {
            if (list.size() > maxSize) {
                throw new EncoderException(list.size() + " elements exceeded max size of: " + maxSize);
            }
            buf.writeCollection(list, element::encode);
        }, buf -> {
            int start = buf.readerIndex();
            int count = buf.readVarInt();
            if (count > maxSize) {
                throw new DecoderException(count + " elements exceeded max size of: " + maxSize);
            }
            buf.readerIndex(start);
            return buf.readCollection(ArrayList::new, element::decode);
        });
    }

    /** An optional value behind a presence flag. */
    public static <T> VanillaCodec<Optional<T>> optional(VanillaCodec<T> value) {
        return of((buf, optional) -> buf.writeOptional(optional, value::encode), buf -> buf.readOptional(value::decode));
    }

    /** {@code codec} seen as another type. */
    public static <A, B> VanillaCodec<B> map(VanillaCodec<A> codec, Function<A, B> to, Function<B, A> from) {
        return of((buf, value) -> codec.encode(buf, from.apply(value)), buf -> to.apply(codec.decode(buf)));
    }

    /** A hand-written layout. */
    public static <T> VanillaCodec<T> of(BiConsumer<FriendlyByteBuf, T> encoder,
                                         Function<FriendlyByteBuf, T> decoder) {
        return new Written<>(encoder, decoder);
    }

    /** Nothing on the wire, always {@code value}; refuses to encode anything else, as 1.21.1's unit codec does. */
    public static <T> VanillaCodec<T> unit(T value) {
        return of((buf, written) -> {
            if (!written.equals(value)) {
                throw new IllegalStateException("Can't encode '" + written + "', expected '" + value + "'");
            }
        }, buf -> value);
    }

    public static <T, F1> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                    Function<F1, T> factory) {
        return of((buf, value) -> codec1.encode(buf, getter1.apply(value)),
                buf -> factory.apply(codec1.decode(buf)));
    }

    public static <T, F1, F2> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                        VanillaCodec<F2> codec2, Function<T, F2> getter2,
                                                        BiFunction<F1, F2, T> factory) {
        return of((buf, value) -> {
            codec1.encode(buf, getter1.apply(value));
            codec2.encode(buf, getter2.apply(value));
        }, buf -> {
            F1 field1 = codec1.decode(buf);
            return factory.apply(field1, codec2.decode(buf));
        });
    }

    public static <T, F1, F2, F3> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                            VanillaCodec<F2> codec2, Function<T, F2> getter2,
                                                            VanillaCodec<F3> codec3, Function<T, F3> getter3,
                                                            Function3<F1, F2, F3, T> factory) {
        return of((buf, value) -> {
            codec1.encode(buf, getter1.apply(value));
            codec2.encode(buf, getter2.apply(value));
            codec3.encode(buf, getter3.apply(value));
        }, buf -> {
            F1 field1 = codec1.decode(buf);
            F2 field2 = codec2.decode(buf);
            return factory.apply(field1, field2, codec3.decode(buf));
        });
    }

    public static <T, F1, F2, F3, F4> VanillaCodec<T> composite(VanillaCodec<F1> codec1, Function<T, F1> getter1,
                                                                VanillaCodec<F2> codec2, Function<T, F2> getter2,
                                                                VanillaCodec<F3> codec3, Function<T, F3> getter3,
                                                                VanillaCodec<F4> codec4, Function<T, F4> getter4,
                                                                Function4<F1, F2, F3, F4, T> factory) {
        return of((buf, value) -> {
            codec1.encode(buf, getter1.apply(value));
            codec2.encode(buf, getter2.apply(value));
            codec3.encode(buf, getter3.apply(value));
            codec4.encode(buf, getter4.apply(value));
        }, buf -> {
            F1 field1 = codec1.decode(buf);
            F2 field2 = codec2.decode(buf);
            F3 field3 = codec3.decode(buf);
            return factory.apply(field1, field2, field3, codec4.decode(buf));
        });
    }

    public static <T, F1, F2, F3, F4, F5> VanillaCodec<T> composite(
            VanillaCodec<F1> codec1, Function<T, F1> getter1, VanillaCodec<F2> codec2, Function<T, F2> getter2,
            VanillaCodec<F3> codec3, Function<T, F3> getter3, VanillaCodec<F4> codec4, Function<T, F4> getter4,
            VanillaCodec<F5> codec5, Function<T, F5> getter5, Function5<F1, F2, F3, F4, F5, T> factory) {
        return of((buf, value) -> {
            codec1.encode(buf, getter1.apply(value));
            codec2.encode(buf, getter2.apply(value));
            codec3.encode(buf, getter3.apply(value));
            codec4.encode(buf, getter4.apply(value));
            codec5.encode(buf, getter5.apply(value));
        }, buf -> {
            F1 field1 = codec1.decode(buf);
            F2 field2 = codec2.decode(buf);
            F3 field3 = codec3.decode(buf);
            F4 field4 = codec4.decode(buf);
            return factory.apply(field1, field2, field3, field4, codec5.decode(buf));
        });
    }

    public static <T, F1, F2, F3, F4, F5, F6> VanillaCodec<T> composite(
            VanillaCodec<F1> codec1, Function<T, F1> getter1, VanillaCodec<F2> codec2, Function<T, F2> getter2,
            VanillaCodec<F3> codec3, Function<T, F3> getter3, VanillaCodec<F4> codec4, Function<T, F4> getter4,
            VanillaCodec<F5> codec5, Function<T, F5> getter5, VanillaCodec<F6> codec6, Function<T, F6> getter6,
            Function6<F1, F2, F3, F4, F5, F6, T> factory) {
        return of((buf, value) -> {
            codec1.encode(buf, getter1.apply(value));
            codec2.encode(buf, getter2.apply(value));
            codec3.encode(buf, getter3.apply(value));
            codec4.encode(buf, getter4.apply(value));
            codec5.encode(buf, getter5.apply(value));
            codec6.encode(buf, getter6.apply(value));
        }, buf -> {
            F1 field1 = codec1.decode(buf);
            F2 field2 = codec2.decode(buf);
            F3 field3 = codec3.decode(buf);
            F4 field4 = codec4.decode(buf);
            F5 field5 = codec5.decode(buf);
            return factory.apply(field1, field2, field3, field4, field5, codec6.decode(buf));
        });
    }

    private record Written<T>(BiConsumer<FriendlyByteBuf, T> encoder, Function<FriendlyByteBuf, T> decoder)
            implements VanillaCodec<T> {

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
