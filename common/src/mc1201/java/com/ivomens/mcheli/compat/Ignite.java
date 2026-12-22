package com.ivomens.mcheli.compat;

import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.ProtectionEnchantment;

/**
 * Setting entities on fire. 1.21.1 has {@code igniteForSeconds(float)}, 1.20.1 {@code setSecondsOnFire(int)};
 * this is the 1.20.1 half. It does what 1.21.1 does: the seconds are not rounded to whole seconds first, and
 * fire protection shortens the burn as 1.20.1's {@code setSecondsOnFire} does (1.21.1 does it through the
 * burning time attribute, which can round one tick differently).
 */
public final class Ignite {

    private static final float TICKS_PER_SECOND = 20.0F;

    private Ignite() {
    }

    /**
     * Sets the entity on fire for {@code seconds} (whole ticks, rounded down), unless it already burns longer.
     * Living entities burn shorter by their fire protection.
     */
    public static void forSeconds(Entity entity, float seconds) {
        int ticks = Mth.floor(seconds * TICKS_PER_SECOND);
        if (entity instanceof LivingEntity living) {
            ticks = ProtectionEnchantment.getFireAfterDampener(living, ticks);
        }
        if (entity.getRemainingFireTicks() < ticks) {
            entity.setRemainingFireTicks(ticks);
        }
    }
}
