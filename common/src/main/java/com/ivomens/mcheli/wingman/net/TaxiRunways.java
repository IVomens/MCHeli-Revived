package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** The runways of a taxi route: departure, optional second departure runway, and arrival. */
public record TaxiRunways(String runwayId, String runwayBId, String arrivalRunwayId) {

    public static final WireCodec<TaxiRunways> CODEC = WireCodec.composite(
            WingmanCodecs.ID, TaxiRunways::runwayId,
            WingmanCodecs.ID, TaxiRunways::runwayBId,
            WingmanCodecs.ID, TaxiRunways::arrivalRunwayId,
            TaxiRunways::new);
}
