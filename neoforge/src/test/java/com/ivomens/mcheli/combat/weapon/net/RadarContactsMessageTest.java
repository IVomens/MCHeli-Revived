package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.golden.MinecraftBootstrap;
import io.netty.buffer.ByteBufUtil;
import io.netty.buffer.Unpooled;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.HexFormat;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** The radar snapshot's hand-written layout: deltas, zigzag numbers, the moving flag, limits and its exact bytes. */
class RadarContactsMessageTest {

    /** SHA-256 of {@link #snapshot()}'s bytes as the {@code StreamCodec} version of the codec wrote them. */
    private static final String SNAPSHOT_SHA256 = "1b029e7ff00e663b7db4b374e819035384a07f6690334272f9b4d5fb84213367";
    /** The bytes of the small snapshot of {@link #theBytesAreTheRecordedOnes}, recorded the same way. */
    private static final String SMALL_HEX = "03018c01040122136d696e6563726166743a6f766572776f726c6403506967"
            + "0902448004ff07060d0100020a0b0e02080a";

    @BeforeAll
    static void bootstrap() {
        MinecraftBootstrap.ensure();
    }

    @Test
    void aSnapshotRoundTrips() {
        RadarContactsMessage message = snapshot();
        RegistryFriendlyByteBuf buf = buffer();
        RadarContactsMessage.TYPE.codec().encode(buf, message);
        RadarContactsMessage copy = RadarContactsMessage.TYPE.codec().decode(buf);
        assertEquals(0, buf.readableBytes());
        assertEquals(message.snapshotSeq(), copy.snapshotSeq());
        assertEquals(List.of(message.originX(), message.originY(), message.originZ()),
                List.of(copy.originX(), copy.originY(), copy.originZ()));
        assertEquals(message.introduced(), copy.introduced());
        assertEquals(message.fixes(), copy.fixes());
        assertArrayEquals(message.unchanged(), copy.unchanged());
    }

    @Test
    void theBytesAreTheRecordedOnes() {
        RegistryFriendlyByteBuf buf = buffer();
        RadarContactsMessage.TYPE.codec().encode(buf, snapshot());
        assertEquals(SNAPSHOT_SHA256, sha256(ByteBufUtil.getBytes(buf)));

        RegistryFriendlyByteBuf small = buffer();
        RadarContactsMessage.TYPE.codec().encode(small, new RadarContactsMessage(3, -1, 70, 2,
                List.of(new RadarContact(17, "minecraft:overworld", "Pig", RadarContactKind.OTHER)),
                List.of(new RadarContactFix(17, 256, -512, 3, 0, 0, 0), new RadarContactFix(20, -1, 0, 1, 5, -6, 7)),
                new int[] {4, 9}));
        assertEquals(SMALL_HEX, ByteBufUtil.hexDump(small));
    }

    @Test
    void limitsAreKept() {
        int[] tooManyIds = new int[RadarContactsMessage.MAX_CONTACTS + 1];
        assertThrows(EncoderException.class, () -> RadarContactsMessage.TYPE.codec().encode(buffer(),
                new RadarContactsMessage(0, 0, 0, 0, List.of(), List.of(), tooManyIds)));

        RegistryFriendlyByteBuf tooMany = buffer();
        tooMany.writeVarLong(1).writeVarInt(0).writeVarInt(0).writeVarInt(0);
        tooMany.writeVarInt(RadarContactsMessage.MAX_CONTACTS + 1);
        assertThrows(DecoderException.class, () -> RadarContactsMessage.TYPE.codec().decode(tooMany));

        RegistryFriendlyByteBuf unknownKind = buffer();
        unknownKind.writeVarLong(1).writeVarInt(0).writeVarInt(0).writeVarInt(0);
        unknownKind.writeVarInt(1).writeVarInt(2).writeUtf("l").writeUtf("n");
        unknownKind.writeVarInt(RadarContactKind.values().length);
        assertThrows(DecoderException.class, () -> RadarContactsMessage.TYPE.codec().decode(unknownKind));
    }

    /** Ids out of order and at the ends of the int range, positions far from the origin, both kinds of fix. */
    private static RadarContactsMessage snapshot() {
        List<RadarContact> introduced = new ArrayList<>();
        int[] ids = {Integer.MIN_VALUE, -5, 0, 1, 2, 300, 70_000, 69_999, Integer.MAX_VALUE};
        RadarContactKind[] kinds = RadarContactKind.values();
        for (int i = 0; i < ids.length; i++) {
            introduced.add(new RadarContact(ids[i], i % 2 == 0 ? "minecraft:overworld" : "mcheli:arena_\u00e9\u4e16",
                    "contact " + i, kinds[i % kinds.length]));
        }
        List<RadarContactFix> fixes = new ArrayList<>();
        for (int i = 0; i < ids.length; i++) {
            int scale = i * 977;
            boolean moving = i % 3 != 0;
            int z = i == 4 ? Integer.MIN_VALUE : scale;
            fixes.add(new RadarContactFix(ids[ids.length - 1 - i], scale * 31, -scale, z,
                    moving ? -i * 13 : 0, moving ? i * 1000 : 0, moving ? (i == 5 ? Integer.MAX_VALUE : -1) : 0));
        }
        int[] unchanged = {Integer.MAX_VALUE, Integer.MIN_VALUE, 0, -1, 1, 128, 16_384, 2_097_152};
        return new RadarContactsMessage(Long.MAX_VALUE - 7, -29_999_984, -64, 29_999_984, introduced, fixes, unchanged);
    }

    private static String sha256(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    private static RegistryFriendlyByteBuf buffer() {
        return new RegistryFriendlyByteBuf(Unpooled.buffer(),
                RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY));
    }
}
