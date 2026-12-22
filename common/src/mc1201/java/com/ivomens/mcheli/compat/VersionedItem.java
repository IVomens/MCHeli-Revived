package com.ivomens.mcheli.compat;

import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * The mod's item base: the vanilla item methods whose signature differs between Minecraft versions, each
 * passed on to a method of the mod's own; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.2). The
 * differences: the tooltip gets a level (a {@code TooltipContext} on 1.21.1), the use duration has no user,
 * the item's own damage after a hit is part of {@code hurtEnemy} ({@code postHurtEnemy} on 1.21.1), the tool
 * check has no stack, and the attack damage of a held item comes from an overridden method (an item property
 * on 1.21.1).
 */
public class VersionedItem extends Item {

    /** The main-hand modifiers of an item made with an attack damage; null for the others. */
    @Nullable
    private final Multimap<Attribute, AttributeModifier> mainHandModifiers;

    public VersionedItem(Item.Properties properties) {
        super(properties);
        this.mainHandModifiers = null;
    }

    /** An item that adds {@code attackDamage} to the holder's attack damage while held in the main hand. */
    public VersionedItem(Item.Properties properties, double attackDamage) {
        super(properties);
        this.mainHandModifiers = ImmutableMultimap.of(Attributes.ATTACK_DAMAGE, new AttributeModifier(
                BASE_ATTACK_DAMAGE_UUID, "Weapon modifier", attackDamage, AttributeModifier.Operation.ADDITION));
    }

    @Override
    public @NotNull Multimap<Attribute, AttributeModifier> getDefaultAttributeModifiers(@NotNull EquipmentSlot slot) {
        return slot == EquipmentSlot.MAINHAND && this.mainHandModifiers != null ? this.mainHandModifiers
                : super.getDefaultAttributeModifiers(slot);
    }

    @Override
    public final void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                      @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        appendTooltip(stack, tooltip, flag);
    }

    /** Adds the item's lines to the tooltip of {@code stack} (vanilla adds none). Called on the client. */
    public void appendTooltip(@NotNull ItemStack stack, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
    }

    @Override
    public final int getUseDuration(@NotNull ItemStack stack) {
        return useDuration(stack);
    }

    /** How many ticks the item can be used (held down) for; 0 when it cannot be. */
    public int useDuration(@NotNull ItemStack stack) {
        return super.getUseDuration(stack);
    }

    @Override
    public final boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        // 1.21.1 calls the second step itself, after the hit; 1.20.1 has only this one
        boolean accepted = hitEnemy(stack, target, attacker);
        if (accepted) {
            afterHitEnemy(stack, target, attacker);
        }
        return accepted;
    }

    /** {@code attacker} hit {@code target} with the stack; true if {@link #afterHitEnemy} should follow. */
    public boolean hitEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        return super.hurtEnemy(stack, target, attacker);
    }

    /** After a hit that {@link #hitEnemy} accepted, on the server: typically wears the stack. */
    public void afterHitEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
    }

    @Override
    public final boolean isCorrectToolForDrops(@NotNull BlockState state) {
        // vanilla 1.20.1 asks without a stack; the mod's tools do not depend on it
        return isCorrectTool(getDefaultInstance(), state);
    }

    /** Whether a block broken with the stack drops its items. */
    public boolean isCorrectTool(@NotNull ItemStack stack, @NotNull BlockState state) {
        return super.isCorrectToolForDrops(state);
    }
}
