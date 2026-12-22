package com.ivomens.mcheli.gametest.compat;

import net.minecraft.network.syncher.EntityDataAccessor;

/**
 * The id of a synched entity data accessor, the number its value carries in an entity data packet.
 *
 * <p>Minecraft 1.20.1: the accessor is a class and its id is {@code getId()}.
 */
public final class EntityDataIds {

    private EntityDataIds() {
    }

    public static int id(EntityDataAccessor<?> accessor) {
        return accessor.getId();
    }
}
