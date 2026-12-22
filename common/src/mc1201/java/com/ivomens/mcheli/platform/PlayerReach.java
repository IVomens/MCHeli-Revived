package com.ivomens.mcheli.platform;

import net.minecraft.world.entity.player.Player;

/**
 * How far a player reaches to interact with entities, on Minecraft 1.20.1, which has no entity interaction range
 * attribute of its own (1.21.1 reads {@code player.entity_interaction_range}). A loader with a reach attribute
 * implements it (Forge reads {@code forge:entity_reach}); without an implementation, {@code compat.Reach} uses the
 * defaults of 1.21.1's attribute (Fabric). This interface exists on 1.20.1 only.
 */
public interface PlayerReach {

    /** The player's reach in blocks, creative bonus included. */
    double entityInteractionRange(Player player);
}
