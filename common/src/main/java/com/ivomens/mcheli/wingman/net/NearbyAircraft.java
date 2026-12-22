package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** An aircraft the player could take as a wingman or send on an order. */
public record NearbyAircraft(UUID id, String name) {

    public static final WireCodec<NearbyAircraft> CODEC = WireCodec.composite(
            WireCodec.UUID, NearbyAircraft::id,
            WingmanCodecs.NAME, NearbyAircraft::name,
            NearbyAircraft::new);
}
