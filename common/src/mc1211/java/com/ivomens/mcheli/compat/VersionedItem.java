package com.ivomens.mcheli.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import java.util.List;

/**
 * The mod's item base: the vanilla item methods whose signature differs between Minecraft versions, each
 * passed on to a method of the mod's own; this is the 1.21.1 half (docs/PORT_1_20_1.md §5.2). The
 * differences: the tooltip gets a {@code TooltipContext} (a level on 1.20.1), the use duration gets the
 * user, the item's own damage after a hit has its own method ({@code postHurtEnemy}, part of
 * {@code hurtEnemy} on 1.20.1), the tool check gets the stack, and the attack damage of a held item is an
 * item property (an overridden method on 1.20.1).
 */
public class VersionedItem extends Item {

    public VersionedItem(Item.Properties properties) {
        super(properties);
    }

    /** An item that adds {@code attackDamage} to the holder's attack damage while held in the main hand. */
    public VersionedItem(Item.Properties properties, double attackDamage) {
        super(properties.attributes(ItemAttributeModifiers.builder()
                .add(Attributes.ATTACK_DAMAGE,
                        new AttributeModifier(BASE_ATTACK_DAMAGE_ID, attackDamage, AttributeModifier.Operation.ADD_VALUE),
                        EquipmentSlotGroup.MAINHAND)
                .build()));
    }

    @Override
    public final void appendHoverText(@NotNull ItemStack stack, @NotNull TooltipContext context,
                                      @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
        appendTooltip(stack, tooltip, flag);
    }

    /** Adds the item's lines to the tooltip of {@code stack} (vanilla adds none). Called on the client. */
    public void appendTooltip(@NotNull ItemStack stack, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
    }

    @Override
    public final int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity entity) {
        return useDuration(stack);
    }

    /** How many ticks the item can be used (held down) for; 0 when it cannot be. */
    public int useDuration(@NotNull ItemStack stack) {
        // vanilla's answer only depends on the stack (the eating time of food)
        return super.getUseDuration(stack, null);
    }

    @Override
    public final boolean hurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        return hitEnemy(stack, target, attacker);
    }

    /** {@code attacker} hit {@code target} with the stack; true if {@link #afterHitEnemy} should follow. */
    public boolean hitEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public final void postHurtEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        afterHitEnemy(stack, target, attacker);
    }

    /** After a hit that {@link #hitEnemy} accepted, on the server: typically wears the stack. */
    public void afterHitEnemy(@NotNull ItemStack stack, @NotNull LivingEntity target, @NotNull LivingEntity attacker) {
        super.postHurtEnemy(stack, target, attacker);
    }

    @Override
    public final boolean isCorrectToolForDrops(@NotNull ItemStack stack, @NotNull BlockState state) {
        return isCorrectTool(stack, state);
    }

    /** Whether a block broken with the stack drops its items. */
    public boolean isCorrectTool(@NotNull ItemStack stack, @NotNull BlockState state) {
        return super.isCorrectToolForDrops(stack, state);
    }
}
