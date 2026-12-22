package com.ivomens.mcheli.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * How far a player reaches to interact with entities. 1.21.1 has the entity interaction range attribute and
 * {@code Player.canInteractWithEntity}; this is the 1.21.1 half, which calls it.
 */
public final class Reach {

    private Reach() {
    }

    /** True when the box is within the player's entity interaction range from its eyes, plus {@code buffer}. */
    public static boolean canInteractWithEntity(Player player, AABB box, double buffer) {
        return player.canInteractWithEntity(box, buffer);
    }
}
