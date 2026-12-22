package com.ivomens.mcheli.compat;

import net.minecraft.world.entity.Entity;

/**
 * Setting entities on fire. 1.21.1 has {@code igniteForSeconds(float)}, 1.20.1 {@code setSecondsOnFire(int)};
 * this is the 1.21.1 half, which calls the former.
 */
public final class Ignite {

    private Ignite() {
    }

    /**
     * Sets the entity on fire for {@code seconds} (whole ticks, rounded down), unless it already burns longer.
     * Living entities burn shorter by their fire protection.
     */
    public static void forSeconds(Entity entity, float seconds) {
        entity.igniteForSeconds(seconds);
    }
}
