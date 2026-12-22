package com.ivomens.mcheli.api.vehicle.data;

import net.minecraft.network.FriendlyByteBuf;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * The records behind {@link SyncCodec#composite}: one final class per arity with the codecs and getters in plain
 * fields, so encoding a record is a straight run of calls, as in vanilla's {@code StreamCodec.composite}.
 */
final class SyncComposites {

    private SyncComposites() {
    }

    static final class Of1<T, F1> implements SyncCodec<T> {

        private final SyncCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final Function<F1, T> factory;

        Of1(SyncCodec<F1> codec1, Function<T, F1> getter1,
            Function<F1, T> factory) {
            this.codec1 = codec1;
            this.getter1 = getter1;
            this.factory = factory;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec1.encode(buf, this.getter1.apply(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            F1 field1 = this.codec1.decode(buf);
            return this.factory.apply(field1);
        }
    }

    static final class Of2<T, F1, F2> implements SyncCodec<T> {

        private final SyncCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final SyncCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final BiFunction<F1, F2, T> factory;

        Of2(SyncCodec<F1> codec1, Function<T, F1> getter1,
            SyncCodec<F2> codec2, Function<T, F2> getter2,
            BiFunction<F1, F2, T> factory) {
            this.codec1 = codec1;
            this.getter1 = getter1;
            this.codec2 = codec2;
            this.getter2 = getter2;
            this.factory = factory;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec1.encode(buf, this.getter1.apply(value));
            this.codec2.encode(buf, this.getter2.apply(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            F1 field1 = this.codec1.decode(buf);
            F2 field2 = this.codec2.decode(buf);
            return this.factory.apply(field1, field2);
        }
    }

    static final class Of3<T, F1, F2, F3> implements SyncCodec<T> {

        private final SyncCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final SyncCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final SyncCodec<F3> codec3;
        private final Function<T, F3> getter3;
        private final SyncCodec.Function3<F1, F2, F3, T> factory;

        Of3(SyncCodec<F1> codec1, Function<T, F1> getter1,
            SyncCodec<F2> codec2, Function<T, F2> getter2,
            SyncCodec<F3> codec3, Function<T, F3> getter3,
            SyncCodec.Function3<F1, F2, F3, T> factory) {
            this.codec1 = codec1;
            this.getter1 = getter1;
            this.codec2 = codec2;
            this.getter2 = getter2;
            this.codec3 = codec3;
            this.getter3 = getter3;
            this.factory = factory;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec1.encode(buf, this.getter1.apply(value));
            this.codec2.encode(buf, this.getter2.apply(value));
            this.codec3.encode(buf, this.getter3.apply(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            F1 field1 = this.codec1.decode(buf);
            F2 field2 = this.codec2.decode(buf);
            F3 field3 = this.codec3.decode(buf);
            return this.factory.apply(field1, field2, field3);
        }
    }

    static final class Of4<T, F1, F2, F3, F4> implements SyncCodec<T> {

        private final SyncCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final SyncCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final SyncCodec<F3> codec3;
        private final Function<T, F3> getter3;
        private final SyncCodec<F4> codec4;
        private final Function<T, F4> getter4;
        private final SyncCodec.Function4<F1, F2, F3, F4, T> factory;

        Of4(SyncCodec<F1> codec1, Function<T, F1> getter1,
            SyncCodec<F2> codec2, Function<T, F2> getter2,
            SyncCodec<F3> codec3, Function<T, F3> getter3,
            SyncCodec<F4> codec4, Function<T, F4> getter4,
            SyncCodec.Function4<F1, F2, F3, F4, T> factory) {
            this.codec1 = codec1;
            this.getter1 = getter1;
            this.codec2 = codec2;
            this.getter2 = getter2;
            this.codec3 = codec3;
            this.getter3 = getter3;
            this.codec4 = codec4;
            this.getter4 = getter4;
            this.factory = factory;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec1.encode(buf, this.getter1.apply(value));
            this.codec2.encode(buf, this.getter2.apply(value));
            this.codec3.encode(buf, this.getter3.apply(value));
            this.codec4.encode(buf, this.getter4.apply(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            F1 field1 = this.codec1.decode(buf);
            F2 field2 = this.codec2.decode(buf);
            F3 field3 = this.codec3.decode(buf);
            F4 field4 = this.codec4.decode(buf);
            return this.factory.apply(field1, field2, field3, field4);
        }
    }
}
