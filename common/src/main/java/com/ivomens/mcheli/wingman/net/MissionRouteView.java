package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.List;

/** A saved mission route and its nodes in text form. */
public record MissionRouteView(String name, List<String> nodes) {

    public static final WireCodec<MissionRouteView> CODEC = WireCodec.composite(
            WingmanCodecs.NAME, MissionRouteView::name,
            WingmanCodecs.MISSION_NODES, MissionRouteView::nodes,
            MissionRouteView::new);

    public MissionRouteView {
        nodes = List.copyOf(nodes);
    }
}
