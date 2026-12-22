package com.ivomens.mcheli.networking.codec;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Random;
import java.util.UUID;

import static com.ivomens.mcheli.networking.codec.WireAssert.sameAsVanilla;

/** Records of one to six fields, the arities the messages use, against {@code StreamCodec.composite}. */
class WireCompositeTest {

    private static final int SAMPLES = 1000;
    private static final UUID NO_ID = new UUID(0L, 0L);

    private final Random random = new Random(6L);

    private record Fields(int count, float speed, String name, boolean on, UUID id, List<Double> values) {
    }

    @Test
    void everyArityWritesFieldsInOrder() {
        List<StreamCodec<FriendlyByteBuf, Fields>> vanilla = vanillaCodecs();
        List<WireCodec<Fields>> wire = wireCodecs();
        for (int arity = 1; arity <= 6; arity++) {
            for (int i = 0; i < SAMPLES; i++) {
                sameAsVanilla(vanilla.get(arity - 1), wire.get(arity - 1), sample(arity));
            }
        }
    }

    @Test
    void nestedComposites() {
        StreamCodec<FriendlyByteBuf, List<Fields>> vanilla = vanillaCodecs().get(5).apply(ByteBufCodecs.list(8));
        WireCodec<List<Fields>> wire = WireCodec.list(wireCodecs().get(5), 8);
        for (int i = 0; i < SAMPLES; i++) {
            Fields[] items = new Fields[this.random.nextInt(9)];
            for (int j = 0; j < items.length; j++) {
                items[j] = sample(6);
            }
            sameAsVanilla(vanilla, wire, List.of(items));
        }
    }

    private Fields sample(int arity) {
        return new Fields(this.random.nextInt() >> this.random.nextInt(32),
                arity >= 2 ? Float.intBitsToFloat(this.random.nextInt()) : 0F,
                arity >= 3 ? Integer.toString(this.random.nextInt(), 36) : "",
                arity >= 4 && this.random.nextBoolean(),
                arity >= 5 ? new UUID(this.random.nextLong(), this.random.nextLong()) : NO_ID,
                arity >= 6 ? this.random.doubles(this.random.nextInt(5)).boxed().toList() : List.of());
    }

    private static List<StreamCodec<FriendlyByteBuf, Fields>> vanillaCodecs() {
        StreamCodec<ByteBuf, String> name = ByteBufCodecs.stringUtf8(16);
        StreamCodec<FriendlyByteBuf, List<Double>> values = ByteBufCodecs.DOUBLE.<FriendlyByteBuf>cast()
                .apply(ByteBufCodecs.list(4));
        return List.of(
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Fields::count,
                        count -> new Fields(count, 0F, "", false, NO_ID, List.of())),
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Fields::count, ByteBufCodecs.FLOAT, Fields::speed,
                        (count, speed) -> new Fields(count, speed, "", false, NO_ID, List.of())),
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Fields::count, ByteBufCodecs.FLOAT, Fields::speed,
                        name, Fields::name,
                        (count, speed, text) -> new Fields(count, speed, text, false, NO_ID, List.of())),
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Fields::count, ByteBufCodecs.FLOAT, Fields::speed,
                        name, Fields::name, ByteBufCodecs.BOOL, Fields::on,
                        (count, speed, text, on) -> new Fields(count, speed, text, on, NO_ID, List.of())),
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Fields::count, ByteBufCodecs.FLOAT, Fields::speed,
                        name, Fields::name, ByteBufCodecs.BOOL, Fields::on, UUIDUtil.STREAM_CODEC, Fields::id,
                        (count, speed, text, on, id) -> new Fields(count, speed, text, on, id, List.of())),
                StreamCodec.composite(ByteBufCodecs.VAR_INT, Fields::count, ByteBufCodecs.FLOAT, Fields::speed,
                        name, Fields::name, ByteBufCodecs.BOOL, Fields::on, UUIDUtil.STREAM_CODEC, Fields::id,
                        values, Fields::values, Fields::new));
    }

    private static List<WireCodec<Fields>> wireCodecs() {
        WireCodec<String> name = WireCodec.utf(16);
        WireCodec<List<Double>> values = WireCodec.list(WireCodec.DOUBLE, 4);
        return List.of(
                WireCodec.composite(WireCodec.VAR_INT, Fields::count,
                        count -> new Fields(count, 0F, "", false, NO_ID, List.of())),
                WireCodec.composite(WireCodec.VAR_INT, Fields::count, WireCodec.FLOAT, Fields::speed,
                        (count, speed) -> new Fields(count, speed, "", false, NO_ID, List.of())),
                WireCodec.composite(WireCodec.VAR_INT, Fields::count, WireCodec.FLOAT, Fields::speed,
                        name, Fields::name,
                        (count, speed, text) -> new Fields(count, speed, text, false, NO_ID, List.of())),
                WireCodec.composite(WireCodec.VAR_INT, Fields::count, WireCodec.FLOAT, Fields::speed,
                        name, Fields::name, WireCodec.BOOL, Fields::on,
                        (count, speed, text, on) -> new Fields(count, speed, text, on, NO_ID, List.of())),
                WireCodec.composite(WireCodec.VAR_INT, Fields::count, WireCodec.FLOAT, Fields::speed,
                        name, Fields::name, WireCodec.BOOL, Fields::on, WireCodec.UUID, Fields::id,
                        (count, speed, text, on, id) -> new Fields(count, speed, text, on, id, List.of())),
                WireCodec.composite(WireCodec.VAR_INT, Fields::count, WireCodec.FLOAT, Fields::speed,
                        name, Fields::name, WireCodec.BOOL, Fields::on, WireCodec.UUID, Fields::id,
                        values, Fields::values, Fields::new));
    }
}
