package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.core.BlockPos;

/** Applies the changes made in the marker screen to the marker block at {@code pos}. */
public record UpdateMarkerMessage(BlockPos pos, MarkerSettings settings) implements ServerboundMessage {

    private static final WireCodec<UpdateMarkerMessage> CODEC = WireCodec.composite(
            WireCodec.BLOCK_POS, UpdateMarkerMessage::pos,
            MarkerSettings.CODEC, UpdateMarkerMessage::settings,
            UpdateMarkerMessage::new);

    public static final MessageType<UpdateMarkerMessage> TYPE = MessageType.serverbound("wingman/update_marker", CODEC);

    @Override
    public MessageType<UpdateMarkerMessage> messageType() {
        return TYPE;
    }
}
