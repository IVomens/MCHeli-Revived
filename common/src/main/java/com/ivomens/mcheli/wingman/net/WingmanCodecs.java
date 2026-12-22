package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.core.wingman.airfield.MarkerType;
import com.ivomens.mcheli.core.wingman.mission.MissionType;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.List;

/** Field codecs and bounds shared by the wingman messages. */
final class WingmanCodecs {

    /** Marker, base, route and runway ids. */
    static final int ID_LENGTH = 256;
    /** Aircraft and mission route names. */
    static final int NAME_LENGTH = 256;
    /** Short labels: wingman states and weapon types. */
    static final int STATE_LENGTH = 64;
    /** One mission node in text form, such as {@code flyto:120,80,-40}. */
    static final int NODE_LENGTH = 256;
    /** Entries of the lists the planner screens show (aircraft, routes, markers). */
    static final int MAX_LIST = 4096;
    static final int MAX_WAYPOINTS = 1024;
    static final int MAX_NODES = 1024;
    static final int MAX_WEAPONS = 64;

    static final WireCodec<String> ID = WireCodec.utf(ID_LENGTH);
    static final WireCodec<String> NAME = WireCodec.utf(NAME_LENGTH);
    static final WireCodec<String> STATE = WireCodec.utf(STATE_LENGTH);
    static final WireCodec<MarkerType> MARKER_TYPE = WireCodec.enumOf(MarkerType.class);
    static final WireCodec<List<String>> WAYPOINT_IDS = WireCodec.list(ID, MAX_WAYPOINTS);
    static final WireCodec<List<String>> MISSION_NODES = WireCodec.list(WireCodec.utf(NODE_LENGTH), MAX_NODES);
    static final WireCodec<List<String>> WEAPONS = WireCodec.list(STATE, MAX_WEAPONS);
    static final WireCodec<List<MissionType>> MISSION_TYPES =
            WireCodec.list(WireCodec.enumOf(MissionType.class), MissionType.values().length);

    private WingmanCodecs() {
    }

    static <T> WireCodec<List<T>> listOf(WireCodec<T> element) {
        return WireCodec.list(element, MAX_LIST);
    }
}
