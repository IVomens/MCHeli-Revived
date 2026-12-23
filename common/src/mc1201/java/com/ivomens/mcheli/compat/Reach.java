package com.ivomens.mcheli.compat;

import com.ivomens.mcheli.platform.PlayerReach;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.ServiceLoader;

/**
 * How far a player reaches to interact with entities. 1.20.1 has no entity interaction range attribute; this
 * 1.20.1 half measures as 1.21.1's {@code Player.canInteractWithEntity} does, with the loader's reach when it has
 * one ({@link PlayerReach}: Forge's {@code forge:entity_reach} attribute) and otherwise with the defaults of 1.21.1's
 * attribute: 3 blocks, 5 in creative mode (Fabric).
 */
public final class Reach {

    private static final double SURVIVAL_RANGE = 3.0;
    private static final double CREATIVE_RANGE = 5.0;

    private static final PlayerReach REACH = ServiceLoader.load(PlayerReach.class, Reach.class.getClassLoader())
            .findFirst().orElse(player -> player.isCreative() ? CREATIVE_RANGE : SURVIVAL_RANGE);

    private Reach() {
    }

    /** True when the box is within the player's entity interaction range from its eyes, plus {@code buffer}. */
    public static boolean canInteractWithEntity(Player player, AABB box, double buffer) {
        double range = REACH.entityInteractionRange(player) + buffer;
        return box.distanceToSqr(player.getEyePosition()) < range * range;
    }
}
