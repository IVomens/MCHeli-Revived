package com.ivomens.mcheli.compat;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;

/**
 * Where a passenger's position is relative to the point it rides at. 1.21.1 has attachment points
 * ({@code getVehicleAttachmentPoint}), 1.20.1 riding offsets ({@code getMyRidingOffset}); this is the 1.20.1
 * half.
 *
 * <p>Players sit where they sit on 1.21.1: 0.6 blocks below the seat ({@code Player.DEFAULT_VEHICLE_ATTACHMENT}),
 * where 1.20.1's own offset would put them 0.35 below, so seats, cameras and the HUD are the same on both. Other
 * passengers use 1.20.1's riding offset: 1.21.1's per-type attachments have no 1.20.1 counterpart.
 */
public final class Riding {

    /** 1.21.1's {@code Player.DEFAULT_VEHICLE_ATTACHMENT} height. */
    private static final double PLAYER_VEHICLE_ATTACHMENT_Y = 0.6;

    private Riding() {
    }

    /**
     * How far above the passenger's position the point it rides on is, in blocks: a rider is placed this much
     * below its seat.
     */
    public static double vehicleAttachmentY(Entity passenger, Entity vehicle) {
        return passenger instanceof Player ? PLAYER_VEHICLE_ATTACHMENT_Y : -passenger.getMyRidingOffset();
    }
}
