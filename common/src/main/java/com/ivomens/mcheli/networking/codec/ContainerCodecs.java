package com.ivomens.mcheli.networking.codec;

import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Lists, optional values and enums, laid out as vanilla's {@code ByteBufCodecs} lays them out. */
final class ContainerCodecs {

    /** The most elements a list reserves room for before reading them, as in {@code ByteBufCodecs.collection}. */
    private static final int MAX_PREALLOCATED = 65536;

    private ContainerCodecs() {
    }

    /** The element count as a VarInt, then the elements. */
    static final class ListCodec<T> implements WireCodec<List<T>> {

        private final WireCodec<T> element;
        private final int maxSize;

        ListCodec(WireCodec<T> element, int maxSize) {
            this.element = element;
            this.maxSize = maxSize;
        }

        @Override
        public void encode(FriendlyByteBuf buf, List<T> value) {
            int size = value.size();
            if (size > this.maxSize) {
                throw new EncoderException(size + " elements exceeded max size of: " + this.maxSize);
            }
            buf.writeVarInt(size);
            for (T item : value) {
                this.element.encode(buf, item);
            }
        }

        @Override
        public List<T> decode(FriendlyByteBuf buf) {
            int size = buf.readVarInt();
            if (size > this.maxSize) {
                throw new DecoderException(size + " elements exceeded max size of: " + this.maxSize);
            }
            if (size < 0) {
                throw new DecoderException("Negative element count: " + size);
            }
            if (size == 0) {
                return List.of();
            }
            List<T> items = new ArrayList<>(Math.min(size, MAX_PREALLOCATED));
            for (int i = 0; i < size; i++) {
                items.add(this.element.decode(buf));
            }
            return List.copyOf(items);
        }
    }

    /** A boolean presence flag, then the value if present. */
    static final class OptionalCodec<T> implements WireCodec<Optional<T>> {

        private final WireCodec<T> value;

        OptionalCodec(WireCodec<T> value) {
            this.value = value;
        }

        @Override
        public void encode(FriendlyByteBuf buf, Optional<T> value) {
            if (value.isPresent()) {
                buf.writeBoolean(true);
                this.value.encode(buf, value.get());
            } else {
                buf.writeBoolean(false);
            }
        }

        @Override
        public Optional<T> decode(FriendlyByteBuf buf) {
            return buf.readBoolean() ? Optional.of(this.value.decode(buf)) : Optional.empty();
        }
    }

    /** The ordinal as a VarInt. */
    static final class EnumCodec<E extends Enum<E>> implements WireCodec<E> {

        private final Class<E> type;
        private final E[] values;

        EnumCodec(Class<E> type) {
            this.type = type;
            this.values = type.getEnumConstants();
        }

        @Override
        public void encode(FriendlyByteBuf buf, E value) {
            buf.writeVarInt(value.ordinal());
        }

        @Override
        public E decode(FriendlyByteBuf buf) {
            int ordinal = buf.readVarInt();
            if (ordinal < 0 || ordinal >= this.values.length) {
                throw new DecoderException(this.type.getSimpleName() + " ordinal out of range: " + ordinal);
            }
            return this.values[ordinal];
        }
    }
}
