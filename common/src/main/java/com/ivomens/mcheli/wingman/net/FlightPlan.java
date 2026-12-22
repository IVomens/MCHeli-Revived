package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * How an order is flown: the home base, the base a ferry flight ends at, the arrival route, cruise
 * altitude, time limit, and whether to take off and land vertically.
 */
public record FlightPlan(String baseId, String ferryDestBase, String arrivalRouteId, double cruiseAlt,
                         int timeLimitSeconds, boolean useVstol) {

    public static final WireCodec<FlightPlan> CODEC = WireCodec.composite(
            WingmanCodecs.ID, FlightPlan::baseId,
            WingmanCodecs.ID, FlightPlan::ferryDestBase,
            WingmanCodecs.ID, FlightPlan::arrivalRouteId,
            WireCodec.DOUBLE, FlightPlan::cruiseAlt,
            WireCodec.INT, FlightPlan::timeLimitSeconds,
            WireCodec.BOOL, FlightPlan::useVstol,
            FlightPlan::new);
}
