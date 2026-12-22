package com.ivomens.mcheli.vehicledata;

import com.ivomens.mcheli.api.vehicle.data.SyncCodec;
import com.mojang.serialization.Codec;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * {@code vehicledata/values} carries the same bytes with {@link SyncCodec} as it did when keys took a vanilla
 * {@code StreamCodec} and the message was a {@code StreamCodec} composite: network protocol 14 is unchanged.
 * The old codecs are written out here as they were.
 */
class VehicleDataWireTest {

    private static final StreamCodec<ByteBuf, VehicleDataMessage.Entry> OLD_ENTRY = StreamCodec.composite(
            ResourceLocation.STREAM_CODEC, VehicleDataMessage.Entry::id,
            ByteBufCodecs.BOOL, VehicleDataMessage.Entry::removed,
            ByteBufCodecs.byteArray(VehicleDataMessage.MAX_VALUE_BYTES), VehicleDataMessage.Entry::value,
            VehicleDataMessage.Entry::new);
    private static final StreamCodec<ByteBuf, VehicleDataMessage> OLD_MESSAGE = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, VehicleDataMessage::entityId,
            ByteBufCodecs.<ByteBuf, VehicleDataMessage.Entry, List<VehicleDataMessage.Entry>>collection(
                    ArrayList::new, OLD_ENTRY, VehicleDataMessage.MAX_ENTRIES).map(List::copyOf, list -> list),
            VehicleDataMessage::entries,
            VehicleDataMessage::new);

    private record Mission(String name, int legs, Optional<UUID> leader) {
    }

    private static final StreamCodec<ByteBuf, Mission> OLD_MISSION = StreamCodec.composite(
            ByteBufCodecs.stringUtf8(32), Mission::name,
            ByteBufCodecs.VAR_INT, Mission::legs,
            ByteBufCodecs.optional(UUIDUtil.STREAM_CODEC), Mission::leader,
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
        List<ResourceLocation> places = List.of(id("base"), ResourceLocation.parse("minecraft:plains"));
        List<VehicleDataMessage.Entry> entries = List.of(
                sameEntry(sorties, 300, oldBytes(ByteBufCodecs.VAR_INT, 300)),
                sameEntry(callsign, "Viper 1-1", oldBytes(ByteBufCodecs.STRING_UTF8, "Viper 1-1")),
                sameEntry(mission, strike, oldBytes(OLD_MISSION, strike)),
                sameEntry(visited, places, oldBytes(ByteBufCodecs.<ByteBuf, ResourceLocation, List<ResourceLocation>>
                        collection(ArrayList::new, ResourceLocation.STREAM_CODEC, 8), places)),
                new VehicleDataMessage.Entry(id("gone"), true, new byte[0]));
        VehicleDataMessage message = new VehicleDataMessage(4321, entries);

        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        VehicleDataMessage.TYPE.codec().encode(buf, message);
        byte[] bytes = ByteBufUtil.getBytes(buf);
        assertArrayEquals(oldBytes(OLD_MESSAGE, message), bytes);

        VehicleDataMessage decoded = VehicleDataMessage.TYPE.codec().decode(
                new RegistryFriendlyByteBuf(Unpooled.wrappedBuffer(bytes), RegistryAccess.EMPTY));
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

    private static <T> byte[] oldBytes(StreamCodec<? super RegistryFriendlyByteBuf, T> codec, T value) {
        RegistryFriendlyByteBuf buf = new RegistryFriendlyByteBuf(Unpooled.buffer(), RegistryAccess.EMPTY);
        codec.encode(buf, value);
        return ByteBufUtil.getBytes(buf);
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("mcheli_test", path);
    }
}
