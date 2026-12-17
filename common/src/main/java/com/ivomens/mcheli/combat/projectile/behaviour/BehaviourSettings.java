package com.ivomens.mcheli.combat.projectile.behaviour;

import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.DoubleTag;
import net.minecraft.nbt.IntTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.LongTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;

import java.math.BigInteger;
import java.util.List;
import java.util.Map;

/**
 * Turns the settings a weapon file writes next to a behaviour's id, as YAML read them, into the
 * {@link CompoundTag} the behaviour's factory decodes (with a {@code Codec} and {@code NbtOps}, typically): whole
 * numbers become int tags (long tags when they do not fit), other numbers double tags, booleans byte tags, text
 * string tags, lists list tags and maps compound tags.
 */
public final class BehaviourSettings {

    private BehaviourSettings() {
    }

    /**
     * A new tag of the settings; each factory gets its own, so it may keep or change it.
     *
     * @throws IllegalArgumentException for a value NBT cannot hold: a list of mixed kinds of value, or nothing
     */
    public static CompoundTag toTag(Map<String, Object> settings) {
        CompoundTag tag = new CompoundTag();
        for (Map.Entry<String, Object> entry : settings.entrySet()) {
            tag.put(String.valueOf(entry.getKey()), toTag(entry.getKey(), entry.getValue()));
        }
        return tag;
    }

    @SuppressWarnings("unchecked")
    private static Tag toTag(Object key, Object value) {
        if (value instanceof Boolean flag) {
            return ByteTag.valueOf(flag);
        } else if (value instanceof Integer number) {
            return IntTag.valueOf(number);
        } else if (value instanceof Long number) {
            return LongTag.valueOf(number);
        } else if (value instanceof BigInteger number) {
            return LongTag.valueOf(number.longValue());
        } else if (value instanceof Number number) {
            return DoubleTag.valueOf(number.doubleValue());
        } else if (value instanceof String text) {
            return StringTag.valueOf(text);
        } else if (value instanceof Map<?, ?> map) {
            return toTag((Map<String, Object>) map);
        } else if (value instanceof List<?> list) {
            return listTag(key, list);
        } else if (value == null) {
            throw new IllegalArgumentException("setting '" + key + "' has no value");
        }
        return StringTag.valueOf(value.toString());
    }

    private static ListTag listTag(Object key, List<?> values) {
        ListTag list = new ListTag();
        for (Object value : values) {
            if (!list.addTag(list.size(), toTag(key, value))) {
                throw new IllegalArgumentException("setting '" + key + "' mixes kinds of value in one list");
            }
        }
        return list;
    }
}
