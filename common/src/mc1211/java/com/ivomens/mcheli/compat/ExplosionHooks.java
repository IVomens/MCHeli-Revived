package com.ivomens.mcheli.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.BiConsumer;

/**
 * The vanilla calls of the mod's explosion ({@code McheliExplosion}) that differ between Minecraft versions; the
 * constructor is in {@link VersionedExplosion}. This is the 1.21.1 half (docs/PORT_1_20_1.md §5.2), which makes
 * the calls as they are; the 1.20.1 half does what they do with that version's vanilla:
 *
 * <ul>
 *   <li>entity exemption: {@code Entity.ignoreExplosion(Explosion)} (1.21.1) vs {@code ignoreExplosion()};</li>
 *   <li>knockback: the explosion knockback resistance attribute (1.21.1, given by Blast Protection on each
 *   armour piece) vs the Blast Protection dampener;</li>
 *   <li>breaking a block with its drops: {@code BlockState.onExplosionHit} (1.21.1) vs the inside of
 *   {@code Explosion.finalizeExplosion}.</li>
 * </ul>
 *
 * The methods are static and only forward here, so the JIT inlines them.
 */
public final class ExplosionHooks {

    private ExplosionHooks() {
    }

    /** Whether the entity is out of the explosion's reach (an invisible armour stand, a digging warden). */
    public static boolean ignores(Entity entity, Explosion explosion) {
        return entity.ignoreExplosion(explosion);
    }

    /** How much of an explosion's knockback the entity resists, from 0 (none) to 1 (all). */
    public static double knockbackResistance(LivingEntity entity) {
        return entity.getAttributeValue(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE);
    }

    /**
     * The explosion breaks the (non-air) block: its drops go to {@code drops}, it turns to air and it reacts to
     * being blown up (TNT primes).
     */
    public static void breakBlock(VersionedExplosion explosion, Level level, BlockPos pos, BlockState state,
                                  BiConsumer<ItemStack, BlockPos> drops) {
        state.onExplosionHit(level, pos, explosion, drops);
    }
}
