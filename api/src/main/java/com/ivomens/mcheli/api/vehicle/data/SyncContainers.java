package com.ivomens.mcheli.api.vehicle.data;

import net.minecraft.network.FriendlyByteBuf;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** The {@link SyncCodec}s of lists, optional values and enums, laid out as vanilla's {@code ByteBufCodecs}. */
final class SyncContainers {

    /** The most elements a list reserves room for before reading them, as vanilla does. */
    private static final int MAX_PREALLOCATED = 65536;

    private SyncContainers() {
    }

    /** The element count as a VarInt, then the elements. */
    static final class ListOf<T> implements SyncCodec<List<T>> {

        private final SyncCodec<T> element;
        private final int maxSize;

        ListOf(SyncCodec<T> element, int maxSize) {
            if (maxSize < 0) {
                throw new IllegalArgumentException("maxSize " + maxSize + " is negative");
            }
            this.element = Objects.requireNonNull(element, "element");
            this.maxSize = maxSize;
        }

        @Override
        public void encode(FriendlyByteBuf buf, List<T> value) {
            int size = value.size();
            if (size > this.maxSize) {
                throw new IllegalArgumentException(size + " elements exceeded max size of: " + this.maxSize);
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
                throw new IllegalArgumentException(size + " elements exceeded max size of: " + this.maxSize);
            }
            if (size < 0) {
                throw new IllegalArgumentException("Negative element count: " + size);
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
    static final class OptionalOf<T> implements SyncCodec<Optional<T>> {

        private final SyncCodec<T> value;

        OptionalOf(SyncCodec<T> value) {
            this.value = Objects.requireNonNull(value, "value");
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

    /** The ordinal as a VarInt, read back through a copy of the constants taken once. */
    static final class EnumOf<E extends Enum<E>> implements SyncCodec<E> {

        private final Class<E> type;
        private final E[] values;

        EnumOf(Class<E> type) {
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
                throw new IllegalArgumentException(this.type.getSimpleName() + " ordinal out of range: " + ordinal);
            }
            return this.values[ordinal];
        }
    }
}
