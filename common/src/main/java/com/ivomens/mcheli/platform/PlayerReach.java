package com.ivomens.mcheli.platform;

import net.minecraft.world.entity.player.Player;

/**
 * How far a player reaches to interact with entities, for Minecraft versions without vanilla's entity interaction
 * range attribute ({@code player.entity_interaction_range}, 1.20.5+): the 1.20.1 {@code compat.Reach} asks it. A
 * loader with a reach attribute of its own implements it (Forge 1.20.1 reads {@code forge:entity_reach}); without
 * an implementation, {@code compat.Reach} uses the defaults of 1.21.1's attribute (Fabric 1.20.1). Optional, unlike
 * the services of {@link Services}: no loader implements it on 1.21.1, where the attribute answers.
 */
public interface PlayerReach {

    /** The player's reach in blocks, creative bonus included. */
    double entityInteractionRange(Player player);
}
