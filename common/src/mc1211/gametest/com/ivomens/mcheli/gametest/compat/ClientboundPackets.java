package com.ivomens.mcheli.gametest.compat;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundProjectilePowerPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.protocol.game.GameProtocols;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * Vanilla's play packets as the network pipeline encodes them, for the benchmark's packet meter; this is the
 * 1.21.1 half (docs/PORT_1_20_1.md §5.8). On 1.21.1 the play protocol's stream codec writes the packet id and
 * body to a {@code RegistryFriendlyByteBuf}; on 1.20.1 the protocol gives the id and the packet writes its own
 * body to a {@code FriendlyByteBuf}. The motion packet's getters return blocks per tick on 1.21.1 and the
 * packet's 1/8000 units on 1.20.1. The packet types that start with the entity id are the same, except that
 * 1.20.1 has no projectile power packet.
 */
public final class ClientboundPackets {

    /** Packet types whose body starts with the entity id as a VarInt. */
    private static final Set<Class<?>> LEADING_ENTITY_ID = Set.of(ClientboundAddEntityPacket.class,
            ClientboundSetEntityDataPacket.class, ClientboundMoveEntityPacket.Pos.class,
            ClientboundMoveEntityPacket.PosRot.class, ClientboundMoveEntityPacket.Rot.class,
            ClientboundTeleportEntityPacket.class, ClientboundSetEntityMotionPacket.class,
            ClientboundRotateHeadPacket.class, ClientboundSetPassengersPacket.class, ClientboundAnimatePacket.class,
            ClientboundUpdateAttributesPacket.class, ClientboundHurtAnimationPacket.class,
            ClientboundDamageEventPacket.class, ClientboundProjectilePowerPacket.class,
            ClientboundSetEquipmentPacket.class);

    private final StreamCodec<ByteBuf, Packet<? super ClientGamePacketListener>> codec;

    public ClientboundPackets(RegistryAccess registries) {
        ProtocolInfo<ClientGamePacketListener> protocol =
                GameProtocols.CLIENTBOUND_TEMPLATE.bind(RegistryFriendlyByteBuf.decorator(registries));
        this.codec = protocol.codec();
    }

    /** Whether the packet's body starts with the entity id as a VarInt. */
    public static boolean startsWithEntityId(Packet<?> packet) {
        return LEADING_ENTITY_ID.contains(packet.getClass());
    }

    /** Writes the packet's id and body to {@code out}, as the play protocol's encoder does. */
    @SuppressWarnings("unchecked")
    public void encode(ByteBuf out, Packet<?> packet) {
        this.codec.encode(out, (Packet<? super ClientGamePacketListener>) packet);
    }

    /** The buffer message codecs and entity data are written to: one with the registries on 1.21.1. */
    public static FriendlyByteBuf buffer(ByteBuf out, RegistryAccess registries) {
        return new RegistryFriendlyByteBuf(out, registries);
    }

    /** Writes one synced value as the entity data packet does; {@code buf} comes from {@link #buffer}. */
    public static void writeDataValue(SynchedEntityData.DataValue<?> value, FriendlyByteBuf buf) {
        value.write((RegistryFriendlyByteBuf) buf);
    }

    /**
     * The motion a motion packet gives, in blocks per tick; the packet's getters return it
     * already in blocks per tick on 1.21.1.
     */
    public static Vec3 motion(ClientboundSetEntityMotionPacket packet) {
        return new Vec3(packet.getXa(), packet.getYa(), packet.getZa());
    }
}
