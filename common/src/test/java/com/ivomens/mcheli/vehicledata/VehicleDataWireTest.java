package com.ivomens.mcheli.vehicledata;

import com.ivomens.mcheli.util.Ids;
import com.ivomens.mcheli.api.vehicle.data.SyncCodec;
import com.ivomens.mcheli.test.VanillaCodec;
import com.ivomens.mcheli.test.compat.VanillaCodecs;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@code vehicledata/values} carries the same bytes with {@link SyncCodec} as it did when keys took a vanilla
 * {@code StreamCodec} and the message was a {@code StreamCodec} composite: network protocol 14 is unchanged.
 * The old codecs are written out here as they were (with the running version's vanilla codecs, {@link VanillaCodecs}:
 * on 1.20.1 the same fields in the same order with its own writers).
 */
class VehicleDataWireTest {

    private static final VanillaCodec<VehicleDataMessage.Entry> OLD_ENTRY = VanillaCodecs.composite(
            VanillaCodecs.ID, VehicleDataMessage.Entry::id,
            VanillaCodecs.BOOL, VehicleDataMessage.Entry::removed,
            VanillaCodecs.byteArray(VehicleDataMessage.MAX_VALUE_BYTES), VehicleDataMessage.Entry::value,
            VehicleDataMessage.Entry::new);
    private static final VanillaCodec<VehicleDataMessage> OLD_MESSAGE = VanillaCodecs.composite(
            VanillaCodecs.VAR_INT, VehicleDataMessage::entityId,
            VanillaCodecs.map(VanillaCodecs.list(OLD_ENTRY, VehicleDataMessage.MAX_ENTRIES), List::copyOf,
                    list -> list),
            VehicleDataMessage::entries,
            VehicleDataMessage::new);

    private record Mission(String name, int legs, Optional<UUID> leader) {
    }

    private static final VanillaCodec<Mission> OLD_MISSION = VanillaCodecs.composite(
            VanillaCodecs.stringUtf8(32), Mission::name,
            VanillaCodecs.VAR_INT, Mission::legs,
            VanillaCodecs.optional(VanillaCodecs.UUID), Mission::leader,
            Mission::new);
    private static final SyncCodec<Mission> MISSION = SyncCodec.composite(
            SyncCodec.utf(32), Mission::name,
            SyncCodec.VAR_INT, Mission::legs,
            SyncCodec.optional(SyncCodec.UUID), Mission::leader,
            Mission::new);

    @Test
    void valuesAndMessagesKeepTheirBytes() {
        DataKey<Integer> sorties = new DataKey<>(id("sorties"), Codec.INT, SyncCodec.VAR_INT, 0);
        DataKey<String> callsign = new DataKey<>(id("callsign"), Codec.STRING, SyncCodec.STRING_UTF8, "");
        DataKey<Mission> mission = new DataKey<>(id("mission"), Codec.unit(new Mission("", 0, Optional.empty())),
                MISSION, new Mission("", 0, Optional.empty()));
        DataKey<List<ResourceLocation>> visited = new DataKey<>(id("visited"), ResourceLocation.CODEC.listOf(),
                SyncCodec.list(SyncCodec.ID, 8), List.of());

        Mission strike = new Mission("Strike \u4e2d", 3, Optional.of(new UUID(0x1234L, -5L)));
        List<ResourceLocation> places = List.of(id("base"), Ids.parse("minecraft:plains"));
        List<VehicleDataMessage.Entry> entries = List.of(
                sameEntry(sorties, 300, oldBytes(VanillaCodecs.VAR_INT, 300)),
                sameEntry(callsign, "Viper 1-1", oldBytes(VanillaCodecs.STRING_UTF8, "Viper 1-1")),
                sameEntry(mission, strike, oldBytes(OLD_MISSION, strike)),
                sameEntry(visited, places, oldBytes(VanillaCodecs.list(VanillaCodecs.ID, 8), places)),
                new VehicleDataMessage.Entry(id("gone"), true, new byte[0]));
        VehicleDataMessage message = new VehicleDataMessage(4321, entries);

        FriendlyByteBuf buf = VanillaCodecs.buffer(Unpooled.buffer());
        VehicleDataMessage.TYPE.codec().encode(buf, message);
        byte[] bytes = ByteBufUtil.getBytes(buf);
        assertArrayEquals(oldBytes(OLD_MESSAGE, message), bytes);

        VehicleDataMessage decoded = VehicleDataMessage.TYPE.codec().decode(
                VanillaCodecs.buffer(Unpooled.wrappedBuffer(bytes)));
        assertEquals(message.entityId(), decoded.entityId());
        assertEquals(entries.size(), decoded.entries().size());
        for (int i = 0; i < entries.size(); i++) {
            assertEquals(entries.get(i).id(), decoded.entries().get(i).id());
            assertEquals(entries.get(i).removed(), decoded.entries().get(i).removed());
            assertArrayEquals(entries.get(i).value(), decoded.entries().get(i).value());
        }
        assertEquals(strike, SyncedValues.decode(null, mission, decoded.entries().get(2).value()));
        assertEquals(places, SyncedValues.decode(null, visited, decoded.entries().get(3).value()));
    }

    /** The entry SyncedValues makes holds the bytes the old StreamCodec wrote, and decodes to the value again. */
    private static <T> VehicleDataMessage.Entry sameEntry(DataKey<T> key, T value, byte[] old) {
        VehicleDataMessage.Entry entry = SyncedValues.encode(null, key, value);
        assertArrayEquals(old, entry.value(), () -> "bytes of " + key);
        assertEquals(value, SyncedValues.decode(null, key, entry.value()));
        return entry;
    }

    private static <T> byte[] oldBytes(VanillaCodec<T> codec, T value) {
        FriendlyByteBuf buf = VanillaCodecs.buffer(Unpooled.buffer());
        codec.encode(buf, value);
        return ByteBufUtil.getBytes(buf);
    }

    private static ResourceLocation id(String path) {
        return Ids.of("mcheli_test", path);
    }
}
