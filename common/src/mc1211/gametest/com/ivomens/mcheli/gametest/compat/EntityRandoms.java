package com.ivomens.mcheli.gametest.compat;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;

/**
 * An entity's own random source, for seeding it in the snapshot tests; this is the 1.21.1 half
 * (docs/PORT_1_20_1.md §5.8). Every entity has {@code getRandom()} on 1.21.1; on 1.20.1 only living entities and
 * the mod's own do, while every entity has the same {@code random} field.
 */
public final class EntityRandoms {

    private EntityRandoms() {
    }

    public static RandomSource of(Entity entity) {
        return entity.getRandom();
    }
}
