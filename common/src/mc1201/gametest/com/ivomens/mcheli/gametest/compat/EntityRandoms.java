package com.ivomens.mcheli.gametest.compat;

import com.ivomens.mcheli.compat.VersionedEntity;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

/**
 * An entity's own random source, for seeding it in the snapshot tests; this is the 1.20.1 half
 * (docs/PORT_1_20_1.md §5.8). Every entity has {@code getRandom()} on 1.21.1; on 1.20.1 only living entities and
 * the mod's own do, while every entity has the same {@code random} field. For the others the field is read by
 * reflection, found by its type (its name differs between the loaders' runtime mappings).
 */
public final class EntityRandoms {

    private EntityRandoms() {
    }

    public static RandomSource of(Entity entity) {
        if (entity instanceof LivingEntity living) {
            return living.getRandom();
        }
        if (entity instanceof VersionedEntity versioned) {
            return versioned.getRandom();
        }
        try {
            return (RandomSource) randomField().get(entity);
        } catch (IllegalAccessException e) {
            throw new IllegalStateException("Cannot read the random source of " + entity, e);
        }
    }

    private static Field randomField() {
        for (Field field : Entity.class.getDeclaredFields()) {
            if (field.getType() == RandomSource.class && !Modifier.isStatic(field.getModifiers())) {
                field.setAccessible(true);
                return field;
            }
        }
        throw new IllegalStateException("Entity has no random source field");
    }
}
