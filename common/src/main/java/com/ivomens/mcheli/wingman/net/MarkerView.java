package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.core.wingman.airfield.MarkerType;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.core.BlockPos;

/** A wingman marker as the planner screens show it. */
public record MarkerView(MarkerType type, String id, BlockPos pos) {

    public static final WireCodec<MarkerView> CODEC = WireCodec.composite(
            WingmanCodecs.MARKER_TYPE, MarkerView::type,
            WingmanCodecs.ID, MarkerView::id,
            WireCodec.BLOCK_POS, MarkerView::pos,
            MarkerView::new);
}
