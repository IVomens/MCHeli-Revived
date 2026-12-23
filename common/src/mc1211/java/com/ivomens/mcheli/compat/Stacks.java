package com.ivomens.mcheli.compat;

import com.mojang.serialization.Dynamic;
import net.minecraft.SharedConstants;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;

/**
 * Item stack calls whose form differs between Minecraft versions; this is the 1.21.1 half
 * (docs/PORT_1_20_1.md §5.2). 1.21.1 keeps a stack's data in components and saves a stack as
 * {@code {id, count, components}} through the registries; 1.20.1 keeps it in one NBT tag and saves
 * {@code {id, Count, tag}}.
 */
public final class Stacks {

    /** The data version of Minecraft 1.20.1, whose stacks {@link #parse} upgrades. */
    private static final int DATA_VERSION_1_20_1 = 3465;
    /** The stack count in 1.20.1's layout (a byte); 1.21.1 writes {@code count}. */
    private static final String OLDER_COUNT = "Count";
    private static final String COUNT = "count";

    private Stacks() {
    }

    /** Same item and same data (components here, the NBT tag on 1.20.1); the count is not compared. */
    public static boolean isSameItemSameData(ItemStack first, ItemStack second) {
        return ItemStack.isSameItemSameComponents(first, second);
    }

    /**
     * Writes a non-empty stack together with the entries of {@code into}; returns the written tag, which on
     * 1.21.1 is a copy of {@code into} with the stack's entries added.
     */
    public static Tag save(ItemStack stack, HolderLookup.Provider registries, CompoundTag into) {
        return stack.save(registries, into);
    }

    /**
     * Reads a stack written by {@link #save}; empty when the tag holds none that can be read.
     * <p>
     * On 1.21.1 this also reads a stack in 1.20.1's layout ({@code {id, Count: byte, tag}}), which vanilla's data
     * fixer never upgrades in the mod's own inventories (it does not know them), so a world made on 1.20.1 keeps
     * the items in its vehicles. The stack goes through vanilla's own item stack fixes from 1.20.1's data version,
     * {@code ItemStackComponentizationFix} among them: vanilla's keys of the old {@code tag} become their
     * components and the mod's stack data ({@link StackData}) moves into {@code minecraft:custom_data}, as for the
     * stacks vanilla does upgrade. Stacks in 1.21.1's layout are read as before.
     */
    public static Optional<ItemStack> parse(HolderLookup.Provider registries, CompoundTag tag) {
        return ItemStack.parse(registries, isOlderLayout(tag) ? upgraded(tag) : tag);
    }

    private static boolean isOlderLayout(CompoundTag tag) {
        return tag.contains(OLDER_COUNT, Tag.TAG_ANY_NUMERIC) && !tag.contains(COUNT);
    }

    private static Tag upgraded(CompoundTag older) {
        return DataFixers.getDataFixer().update(References.ITEM_STACK, new Dynamic<Tag>(NbtOps.INSTANCE, older),
                DATA_VERSION_1_20_1, SharedConstants.getCurrentVersion().getDataVersion().getVersion()).getValue();
    }

    /**
     * Damages the stack held by {@code entity} in {@code slot}, breaking it (with the break animation)
     * at its durability; not in creative mode, and only on the server.
     */
    public static void hurtAndBreak(ItemStack stack, int amount, LivingEntity entity, EquipmentSlot slot) {
        stack.hurtAndBreak(amount, entity, slot);
    }

    /** The stack has a durability (NeoForge's condition for an item to be repairable). */
    public static boolean hasDurability(ItemStack stack) {
        return stack.has(DataComponents.MAX_DAMAGE);
    }
}
