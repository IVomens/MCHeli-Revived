package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.core.BlockPos;

/** Opens the configuration screen of the marker block at {@code pos}. */
public record OpenMarkerScreenMessage(BlockPos pos, MarkerSettings settings) implements ClientboundMessage {

    private static final WireCodec<OpenMarkerScreenMessage> CODEC = WireCodec.composite(
            WireCodec.BLOCK_POS, OpenMarkerScreenMessage::pos,
            MarkerSettings.CODEC, OpenMarkerScreenMessage::settings,
            OpenMarkerScreenMessage::new);

    public static final MessageType<OpenMarkerScreenMessage> TYPE =
            MessageType.clientbound("wingman/open_marker_screen", CODEC);

    @Override
    public MessageType<OpenMarkerScreenMessage> messageType() {
        return TYPE;
    }
}
