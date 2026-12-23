package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.PlayerReach;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.common.ForgeMod;

/**
 * How far a player reaches entities, from Forge's {@code forge:entity_reach} attribute (3 blocks), as Minecraft
 * 1.21.1 reads its {@code player.entity_interaction_range} attribute, so mods and commands that change the attribute
 * change MCHeli's reach on both versions. Creative mode adds 2 blocks, as 1.21.1's creative modifier does; Forge's own
 * {@code getEntityReach()} adds 3, which would give MCHeli a longer creative reach on 1.20.1 than on 1.21.1.
 */
public class ForgePlayerReach implements PlayerReach {

    private static final double CREATIVE_BONUS = 2.0;

    @Override
    public double entityInteractionRange(Player player) {
        double range = player.getAttributeValue(ForgeMod.ENTITY_REACH.get());
        return player.isCreative() ? range + CREATIVE_BONUS : range;
    }
}
