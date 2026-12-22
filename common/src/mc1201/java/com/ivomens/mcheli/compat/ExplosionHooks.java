package com.ivomens.mcheli.compat;

import com.ivomens.mcheli.platform.Services;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.Vec3;

import java.util.function.BiConsumer;

/**
 * The vanilla calls of the mod's explosion ({@code McheliExplosion}) that differ between Minecraft versions; the
 * constructor is in {@link VersionedExplosion}. This is the 1.20.1 half (docs/PORT_1_20_1.md §5.2): it does what
 * the 1.21.1 calls do, so an explosion hurts, pushes and breaks the same on both versions.
 *
 * <ul>
 *   <li>Entity exemption: 1.20.1's {@code ignoreExplosion()} has no explosion parameter; the same entities
 *   override it (invisible armour stands, digging wardens).</li>
 *   <li>Knockback: 1.21.1 resists it by the explosion knockback resistance attribute, which Blast Protection
 *   raises by 0.15 a level on each armour piece (summed, at most 1). 1.20.1 has no such attribute, and its
 *   dampener ({@code ProtectionEnchantment.getExplosionKnockbackAfterDampener}) takes the best piece only and
 *   rounds the reduction down to whole numbers, so it hardly ever reduces anything. This computes 1.21.1's value
 *   from the armour instead; only attribute modifiers that other mods add on 1.21.1 have no counterpart.</li>
 *   <li>Breaking a block: 1.21.1's {@code BlockState.onExplosionHit} does not exist; this is its body (the same
 *   loot parameters, {@code spawnAfterBreak}, then air and {@code wasExploded}). The loader decides whether the
 *   block drops and what blowing it up does ({@code GameplayHooks}), as NeoForge's patch of
 *   {@code onExplosionHit} does on 1.21.1. 1.21.1's wind-charge interactions (doors, bells, candles) only
 *   react to the block interaction that 1.20.1 does not have.</li>
 * </ul>
 */
public final class ExplosionHooks {

    /**
     * Explosion knockback resistance per level of Blast Protection on one armour piece, a float as in 1.21.1's
     * enchantment definition ({@code linear}, 0.15 and 0.15 a level above the first).
     */
    private static final float KNOCKBACK_RESISTANCE_PER_LEVEL = 0.15F;

    private ExplosionHooks() {
    }

    /** Whether the entity is out of the explosion's reach (an invisible armour stand, a digging warden). */
    public static boolean ignores(Entity entity, Explosion explosion) {
        return entity.ignoreExplosion();
    }

    /** How much of an explosion's knockback the entity resists, from 0 (none) to 1 (all). */
    public static double knockbackResistance(LivingEntity entity) {
        double resistance = resistance(entity, EquipmentSlot.FEET) + resistance(entity, EquipmentSlot.LEGS)
                + resistance(entity, EquipmentSlot.CHEST) + resistance(entity, EquipmentSlot.HEAD);
        return Math.min(1.0, Math.max(0.0, resistance));
    }

    /** What the Blast Protection of one armour piece adds to the resistance. */
    private static double resistance(LivingEntity entity, EquipmentSlot slot) {
        int level = EnchantmentHelper.getItemEnchantmentLevel(Enchantments.BLAST_PROTECTION,
                entity.getItemBySlot(slot));
        return level > 0 ? KNOCKBACK_RESISTANCE_PER_LEVEL + KNOCKBACK_RESISTANCE_PER_LEVEL * (level - 1) : 0.0;
    }

    /**
     * The explosion breaks the (non-air) block: its drops go to {@code drops}, it turns to air and it reacts to
     * being blown up (TNT primes).
     */
    public static void breakBlock(VersionedExplosion explosion, Level level, BlockPos pos, BlockState state,
                                  BiConsumer<ItemStack, BlockPos> drops) {
        if (Services.GAMEPLAY.canDropFromExplosion(state, level, pos, explosion)
                && level instanceof ServerLevel serverLevel) {
            BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;
            LootParams.Builder loot = new LootParams.Builder(serverLevel)
                    .withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos))
                    .withParameter(LootContextParams.TOOL, ItemStack.EMPTY)
                    .withOptionalParameter(LootContextParams.BLOCK_ENTITY, blockEntity)
                    .withOptionalParameter(LootContextParams.THIS_ENTITY, explosion.getDirectSourceEntity());
            if (explosion.interaction() == Explosion.BlockInteraction.DESTROY_WITH_DECAY) {
                loot.withParameter(LootContextParams.EXPLOSION_RADIUS, explosion.blastRadius());
            }
            state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY,
                    explosion.getIndirectSourceEntity() instanceof Player);
            for (ItemStack stack : state.getDrops(loot)) {
                drops.accept(stack, pos);
            }
        }
        Services.GAMEPLAY.onBlockExploded(state, level, pos, explosion);
    }
}
