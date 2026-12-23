package com.ivomens.mcheli.gametest.compat;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundAnimatePacket;
import net.minecraft.network.protocol.game.ClientboundDamageEventPacket;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.protocol.game.ClientboundUpdateAttributesPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.phys.Vec3;

import java.util.Set;

/**
 * Vanilla's play packets as the network pipeline encodes them, for the benchmark's packet meter; this is the
 * 1.20.1 half (docs/PORT_1_20_1.md §5.8). On 1.21.1 the play protocol's stream codec writes the packet id and
 * body to a {@code RegistryFriendlyByteBuf}; on 1.20.1 the protocol gives the id and the packet writes its own
 * body to a {@code FriendlyByteBuf}, as {@code PacketEncoder} does. The motion packet's getters return blocks per
 * tick on 1.21.1 and the packet's 1/8000 units on 1.20.1. The packet types that start with the entity id
 * are the same, except that 1.20.1 has no projectile power packet.
 */
public final class ClientboundPackets {

    /** Packet types whose body starts with the entity id as a VarInt. */
    private static final Set<Class<?>> LEADING_ENTITY_ID = Set.of(ClientboundAddEntityPacket.class,
            ClientboundSetEntityDataPacket.class, ClientboundMoveEntityPacket.Pos.class,
            ClientboundMoveEntityPacket.PosRot.class, ClientboundMoveEntityPacket.Rot.class,
            ClientboundTeleportEntityPacket.class, ClientboundSetEntityMotionPacket.class,
            ClientboundRotateHeadPacket.class, ClientboundSetPassengersPacket.class, ClientboundAnimatePacket.class,
            ClientboundUpdateAttributesPacket.class, ClientboundHurtAnimationPacket.class,
            ClientboundDamageEventPacket.class, ClientboundSetEquipmentPacket.class);

    /** The motion packet's units: 8000 to a block per tick. */
    private static final double VELOCITY_SCALE = 8000.0;

    public ClientboundPackets(RegistryAccess registries) {
        // the 1.20.1 packets need no registries to be written
    }

    /** Whether the packet's body starts with the entity id as a VarInt. */
    public static boolean startsWithEntityId(Packet<?> packet) {
        return LEADING_ENTITY_ID.contains(packet.getClass());
    }

    /** Writes the packet's id and body to {@code out}, as the play protocol's encoder does. */
    public void encode(ByteBuf out, Packet<?> packet) {
        FriendlyByteBuf buf = new FriendlyByteBuf(out);
        buf.writeVarInt(ConnectionProtocol.PLAY.getPacketId(PacketFlow.CLIENTBOUND, packet));
        packet.write(buf);
    }

    /** The buffer message codecs and entity data are written to: a plain one on 1.20.1. */
    public static FriendlyByteBuf buffer(ByteBuf out, RegistryAccess registries) {
        return new FriendlyByteBuf(out);
    }

    /** Writes one synced value as the entity data packet does; {@code buf} comes from {@link #buffer}. */
    public static void writeDataValue(SynchedEntityData.DataValue<?> value, FriendlyByteBuf buf) {
        value.write(buf);
    }

    /**
     * The motion a motion packet gives, in blocks per tick; the packet's getters return it
     * in 1/8000 blocks per tick on 1.20.1, as the client divides it.
     */
    public static Vec3 motion(ClientboundSetEntityMotionPacket packet) {
        return new Vec3(packet.getXa() / VELOCITY_SCALE, packet.getYa() / VELOCITY_SCALE,
                packet.getZa() / VELOCITY_SCALE);
    }
}
