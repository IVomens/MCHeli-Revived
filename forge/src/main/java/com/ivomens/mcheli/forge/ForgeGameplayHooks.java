package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.GameplayHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.ForgeEventFactory;

import java.util.List;

/** Forge's events and block and item extensions, the same ones the NeoForge module calls (NeoForge kept them). */
public class ForgeGameplayHooks implements GameplayHooks {

    @Override
    public void onExplosionDetonate(Level level, Explosion explosion, List<Entity> entities, double diameter) {
        ForgeEventFactory.onExplosionDetonate(level, explosion, entities, diameter);
    }

    @Override
    public BlockState fluidPlaceBlock(LevelAccessor level, BlockPos pos, BlockPos liquidPos, BlockState state) {
        return ForgeEventFactory.fireFluidPlaceBlockEvent(level, pos, liquidPos, state);
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return Math.max(state.getExplosionResistance(level, pos, explosion),
                state.getFluidState().getExplosionResistance(level, pos, explosion));
    }

    @Override
    public float getBlockExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        return state.getExplosionResistance(level, pos, explosion);
    }

    /**
     * Forge's per-block explosion drop rule. On 1.20.1 blocks have no explosion hit of their own, so the explosion
     * seam asks the loader (this is {@code GameplayHooks.canDropFromExplosion} once that seam is in).
     */
    public boolean canDropFromExplosion(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        return state.canDropFromExplosion(level, pos, explosion);
    }

    /**
     * Forge's per-block explosion removal (air, then {@code wasExploded}, unless the block says otherwise); this is
     * {@code GameplayHooks.onBlockExploded} once the explosion seam is in.
     */
    public void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
        state.onBlockExploded(level, pos, explosion);
    }

    @Override
    public boolean canRiderInteract(Entity vehicle) {
        return vehicle.canRiderInteract();
    }

    @Override
    public Item.Properties noRepair(Item.Properties properties) {
        return properties.setNoRepair();
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        return stack.onItemUseFirst(context);
    }
}
