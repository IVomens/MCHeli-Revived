package com.ivomens.mcheli.compat;

import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

/**
 * How far a player reaches to interact with entities. 1.20.1 has no entity interaction range attribute; this
 * 1.20.1 half measures as 1.21.1's {@code Player.canInteractWithEntity} does with that attribute's default
 * values: 3 blocks, 5 in creative mode. (Forge's own reach attribute is not seen by shared code.)
 */
public final class Reach {

    private static final double SURVIVAL_RANGE = 3.0;
    private static final double CREATIVE_RANGE = 5.0;

    private Reach() {
    }

    /** True when the box is within the player's entity interaction range from its eyes, plus {@code buffer}. */
    public static boolean canInteractWithEntity(Player player, AABB box, double buffer) {
        double range = (player.isCreative() ? CREATIVE_RANGE : SURVIVAL_RANGE) + buffer;
        return box.distanceToSqr(player.getEyePosition()) < range * range;
    }
}
