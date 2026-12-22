package com.ivomens.mcheli.gametest.compat;

import net.minecraft.network.syncher.EntityDataAccessor;

/**
 * The id of a synched entity data accessor, the number its value carries in an entity data packet.
 *
 * <p>Minecraft 1.21.1: the accessor is a record and its id is the {@code id()} component.
 */
public final class EntityDataIds {

    private EntityDataIds() {
    }

    public static int id(EntityDataAccessor<?> accessor) {
        return accessor.id();
    }
}
