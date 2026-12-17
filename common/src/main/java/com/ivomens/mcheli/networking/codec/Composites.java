package com.ivomens.mcheli.networking.codec;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * The records behind {@link WireCodec#composite}: one final class per arity with the codecs and getters in
 * plain fields, so encoding a record is a straight run of calls the JIT can inline, as in vanilla's
 * {@code StreamCodec.composite}. Arities stop at six, the most any message uses; a larger record nests a
 * composite as one of its fields.
 */
final class Composites {

    private Composites() {
    }

    static final class Of1<T, F1> implements WireCodec<T> {

        private final WireCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final Function<F1, T> factory;

        Of1(WireCodec<F1> codec1, Function<T, F1> getter1,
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

    static final class Of2<T, F1, F2> implements WireCodec<T> {

        private final WireCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final WireCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final BiFunction<F1, F2, T> factory;

        Of2(WireCodec<F1> codec1, Function<T, F1> getter1, WireCodec<F2> codec2, Function<T, F2> getter2,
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

    static final class Of3<T, F1, F2, F3> implements WireCodec<T> {

        private final WireCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final WireCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final WireCodec<F3> codec3;
        private final Function<T, F3> getter3;
        private final Function3<F1, F2, F3, T> factory;

        Of3(WireCodec<F1> codec1, Function<T, F1> getter1, WireCodec<F2> codec2, Function<T, F2> getter2,
            WireCodec<F3> codec3, Function<T, F3> getter3,
            Function3<F1, F2, F3, T> factory) {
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

    static final class Of4<T, F1, F2, F3, F4> implements WireCodec<T> {

        private final WireCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final WireCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final WireCodec<F3> codec3;
        private final Function<T, F3> getter3;
        private final WireCodec<F4> codec4;
        private final Function<T, F4> getter4;
        private final Function4<F1, F2, F3, F4, T> factory;

        Of4(WireCodec<F1> codec1, Function<T, F1> getter1, WireCodec<F2> codec2, Function<T, F2> getter2,
            WireCodec<F3> codec3, Function<T, F3> getter3, WireCodec<F4> codec4, Function<T, F4> getter4,
            Function4<F1, F2, F3, F4, T> factory) {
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

    static final class Of5<T, F1, F2, F3, F4, F5> implements WireCodec<T> {

        private final WireCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final WireCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final WireCodec<F3> codec3;
        private final Function<T, F3> getter3;
        private final WireCodec<F4> codec4;
        private final Function<T, F4> getter4;
        private final WireCodec<F5> codec5;
        private final Function<T, F5> getter5;
        private final Function5<F1, F2, F3, F4, F5, T> factory;

        Of5(WireCodec<F1> codec1, Function<T, F1> getter1, WireCodec<F2> codec2, Function<T, F2> getter2,
            WireCodec<F3> codec3, Function<T, F3> getter3, WireCodec<F4> codec4, Function<T, F4> getter4,
            WireCodec<F5> codec5, Function<T, F5> getter5,
            Function5<F1, F2, F3, F4, F5, T> factory) {
            this.codec1 = codec1;
            this.getter1 = getter1;
            this.codec2 = codec2;
            this.getter2 = getter2;
            this.codec3 = codec3;
            this.getter3 = getter3;
            this.codec4 = codec4;
            this.getter4 = getter4;
            this.codec5 = codec5;
            this.getter5 = getter5;
            this.factory = factory;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec1.encode(buf, this.getter1.apply(value));
            this.codec2.encode(buf, this.getter2.apply(value));
            this.codec3.encode(buf, this.getter3.apply(value));
            this.codec4.encode(buf, this.getter4.apply(value));
            this.codec5.encode(buf, this.getter5.apply(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            F1 field1 = this.codec1.decode(buf);
            F2 field2 = this.codec2.decode(buf);
            F3 field3 = this.codec3.decode(buf);
            F4 field4 = this.codec4.decode(buf);
            F5 field5 = this.codec5.decode(buf);
            return this.factory.apply(field1, field2, field3, field4, field5);
        }
    }

    static final class Of6<T, F1, F2, F3, F4, F5, F6> implements WireCodec<T> {

        private final WireCodec<F1> codec1;
        private final Function<T, F1> getter1;
        private final WireCodec<F2> codec2;
        private final Function<T, F2> getter2;
        private final WireCodec<F3> codec3;
        private final Function<T, F3> getter3;
        private final WireCodec<F4> codec4;
        private final Function<T, F4> getter4;
        private final WireCodec<F5> codec5;
        private final Function<T, F5> getter5;
        private final WireCodec<F6> codec6;
        private final Function<T, F6> getter6;
        private final Function6<F1, F2, F3, F4, F5, F6, T> factory;

        Of6(WireCodec<F1> codec1, Function<T, F1> getter1, WireCodec<F2> codec2, Function<T, F2> getter2,
            WireCodec<F3> codec3, Function<T, F3> getter3, WireCodec<F4> codec4, Function<T, F4> getter4,
            WireCodec<F5> codec5, Function<T, F5> getter5, WireCodec<F6> codec6, Function<T, F6> getter6,
            Function6<F1, F2, F3, F4, F5, F6, T> factory) {
            this.codec1 = codec1;
            this.getter1 = getter1;
            this.codec2 = codec2;
            this.getter2 = getter2;
            this.codec3 = codec3;
            this.getter3 = getter3;
            this.codec4 = codec4;
            this.getter4 = getter4;
            this.codec5 = codec5;
            this.getter5 = getter5;
            this.codec6 = codec6;
            this.getter6 = getter6;
            this.factory = factory;
        }

        @Override
        public void encode(FriendlyByteBuf buf, T value) {
            this.codec1.encode(buf, this.getter1.apply(value));
            this.codec2.encode(buf, this.getter2.apply(value));
            this.codec3.encode(buf, this.getter3.apply(value));
            this.codec4.encode(buf, this.getter4.apply(value));
            this.codec5.encode(buf, this.getter5.apply(value));
            this.codec6.encode(buf, this.getter6.apply(value));
        }

        @Override
        public T decode(FriendlyByteBuf buf) {
            F1 field1 = this.codec1.decode(buf);
            F2 field2 = this.codec2.decode(buf);
            F3 field3 = this.codec3.decode(buf);
            F4 field4 = this.codec4.decode(buf);
            F5 field5 = this.codec5.decode(buf);
            F6 field6 = this.codec6.decode(buf);
            return this.factory.apply(field1, field2, field3, field4, field5, field6);
        }
    }
}
