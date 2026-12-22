package com.ivomens.mcheli.compat;

import net.minecraft.world.entity.Entity;

/**
 * Where a passenger's position is relative to the point it rides at. 1.21.1 has attachment points
 * ({@code getVehicleAttachmentPoint}), 1.20.1 riding offsets ({@code getMyRidingOffset}); this is the 1.21.1
 * half, which asks the attachment point.
 */
public final class Riding {

    private Riding() {
    }

    /**
     * How far above the passenger's position the point it rides on is, in blocks: a rider is placed this much
     * below its seat.
     */
    public static double vehicleAttachmentY(Entity passenger, Entity vehicle) {
        return passenger.getVehicleAttachmentPoint(vehicle).y;
    }
}
