package com.ivomens.mcheli.compat;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;

/**
 * Vanilla's spawn packet. 1.21.1 builds it from the {@code ServerEntity} tracker's last sent position and
 * rotation, 1.20.1 from the entity's current ones; this is the 1.21.1 half.
 */
public final class EntityPackets {

    private EntityPackets() {
    }

    /** The spawn packet vanilla sends for the entity. */
    public static Packet<ClientGamePacketListener> addEntity(Entity entity, ServerEntity tracker) {
        return new ClientboundAddEntityPacket(entity, tracker);
    }

    /** The spawn packet vanilla sends for the entity, with the type-specific {@code data} field set. */
    public static Packet<ClientGamePacketListener> addEntity(Entity entity, ServerEntity tracker, int data) {
        return new ClientboundAddEntityPacket(entity, tracker, data);
    }
}
