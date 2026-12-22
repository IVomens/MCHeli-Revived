package com.ivomens.mcheli.compat;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

import java.util.Set;
import java.util.function.Consumer;

/**
 * The mod's own data on an item stack (vehicle fuel and command, UAV pairing, towing, the wrench
 * animation ...), as one NBT compound with the keys every MCHeli version used; this is the 1.20.1 half
 * (docs/PORT_1_20_1.md §5.2). On 1.21.1 the compound is the stack's {@code minecraft:custom_data}
 * component; on 1.20.1 it is the stack's NBT tag without the keys vanilla reads there. Both hold the same
 * keys and values, and vanilla's 1.20.5 upgrade moves exactly those keys into {@code custom_data}.
 *
 * <p>The stack tag is shared with vanilla (damage, enchantments, the custom name ...), so this class only
 * ever reads and replaces the keys that are not vanilla's: {@link #VANILLA_KEYS} are the keys vanilla's
 * 1.20.5 upgrade ({@code ItemStackComponentizationFix}) turns into components for any item; whatever else
 * it finds goes to {@code custom_data}, and that is what this class calls the stack's data.
 */
public final class StackData {

    private static final Set<String> VANILLA_KEYS = Set.of("HideFlags", "Damage", "RepairCost", "CustomModelData",
            "BlockStateTag", "EntityTag", "BlockEntityTag", "Unbreakable", "Enchantments", "display", "CanDestroy",
            "CanPlaceOn", "AttributeModifiers", "Trim");

    private StackData() {
    }

    public static boolean hasTag(ItemStack stack) {
        CompoundTag tag = stack.isEmpty() ? null : stack.getTag();
        if (tag == null) {
            return false;
        }
        for (String key : tag.getAllKeys()) {
            if (!VANILLA_KEYS.contains(key)) {
                return true;
            }
        }
        return false;
    }

    /** A copy of the stack's tag (empty tag if none). Modifying it does not modify the stack. */
    public static CompoundTag getTag(ItemStack stack) {
        CompoundTag data = new CompoundTag();
        CompoundTag tag = stack.getTag();
        if (tag != null) {
            for (String key : tag.getAllKeys()) {
                if (!VANILLA_KEYS.contains(key)) {
                    data.put(key, tag.get(key).copy());
                }
            }
        }
        return data;
    }

    /** Replaces the stack's tag. A null or empty tag removes it. */
    public static void setTag(ItemStack stack, CompoundTag tag) {
        if (stack.isEmpty()) {
            return;
        }
        CompoundTag stackTag = stack.getTag();
        CompoundTag kept = new CompoundTag();
        if (stackTag != null) {
            for (String key : stackTag.getAllKeys()) {
                if (VANILLA_KEYS.contains(key)) {
                    kept.put(key, stackTag.get(key));
                }
            }
        }
        if (tag != null) {
            for (String key : tag.getAllKeys()) {
                if (!VANILLA_KEYS.contains(key)) {
                    kept.put(key, tag.get(key).copy());
                }
            }
        }
        stack.setTag(kept.isEmpty() ? null : kept);
    }

    /** Read-modify-write the stack's tag. */
    public static void update(ItemStack stack, Consumer<CompoundTag> editor) {
        CompoundTag tag = getTag(stack);
        editor.accept(tag);
        setTag(stack, tag);
    }
}
