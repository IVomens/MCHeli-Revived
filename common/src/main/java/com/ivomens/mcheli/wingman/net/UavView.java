package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/** An aircraft in the planner: its state and, on a mission, how far along the route it is. */
public record UavView(UUID id, String name, String state, int nodeIndex, int nodeCount) {

    public static final WireCodec<UavView> CODEC = WireCodec.composite(
            WireCodec.UUID, UavView::id,
            WingmanCodecs.NAME, UavView::name,
            WingmanCodecs.STATE, UavView::state,
            WireCodec.INT, UavView::nodeIndex,
            WireCodec.INT, UavView::nodeCount,
            UavView::new);
}
