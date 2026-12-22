package com.ivomens.mcheli.compat.client;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;

/**
 * Adding an entity that exists only on the client to the client level. 1.21.1 has {@code ClientLevel.addEntity},
 * 1.20.1 {@code putNonPlayerEntity(id, entity)}; this is the 1.20.1 half. Both replace an entity of the same id.
 */
public final class ClientEntities {

    private ClientEntities() {
    }

    /** Adds the entity, which already has its id, to the level. */
    public static void add(ClientLevel level, Entity entity) {
        level.putNonPlayerEntity(entity.getId(), entity);
    }
}
