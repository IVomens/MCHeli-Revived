package com.ivomens.mcheli.compat;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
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

    /** Reads a stack written by {@link #save}; empty when the tag holds none that can be read. */
    public static Optional<ItemStack> parse(HolderLookup.Provider registries, CompoundTag tag) {
        return ItemStack.parse(registries, tag);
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
