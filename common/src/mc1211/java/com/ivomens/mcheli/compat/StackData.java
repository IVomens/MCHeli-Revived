package com.ivomens.mcheli.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

import java.util.function.Consumer;

/**
 * The mod's own data on an item stack (vehicle fuel and command, UAV pairing, towing, the wrench
 * animation ...), as one NBT compound with the keys every MCHeli version used; this is the 1.21.1 half
 * (docs/PORT_1_20_1.md §5.2). On 1.21.1 the compound is the stack's {@code minecraft:custom_data}
 * component; on 1.20.1 it is the stack's NBT tag without the keys vanilla reads there. Both hold the same
 * keys and values, and vanilla's 1.20.5 upgrade moves exactly those keys into {@code custom_data}.
 */
public final class StackData {
    private StackData() {
    }

    public static boolean hasTag(ItemStack stack) {
        return !stack.isEmpty() && stack.has(DataComponents.CUSTOM_DATA);
    }

    /** A copy of the stack's tag (empty tag if none). Modifying it does not modify the stack. */
    public static CompoundTag getTag(ItemStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    /** Replaces the stack's tag. A null or empty tag removes it. */
    public static void setTag(ItemStack stack, CompoundTag tag) {
        if (tag == null || tag.isEmpty()) {
            stack.remove(DataComponents.CUSTOM_DATA);
        } else {
            stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        }
    }

    /** Read-modify-write the stack's tag. */
    public static void update(ItemStack stack, Consumer<CompoundTag> editor) {
        CustomData.update(DataComponents.CUSTOM_DATA, stack, editor);
    }
}
