package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.core.BlockPos;

/** Marks a block position on the player's HUD. */
public record MarkPositionMessage(BlockPos pos) implements ClientboundMessage {

    private static final WireCodec<MarkPositionMessage> CODEC = WireCodec.composite(
            WireCodec.BLOCK_POS, MarkPositionMessage::pos,
            MarkPositionMessage::new);

    public static final MessageType<MarkPositionMessage> TYPE =
            MessageType.clientbound("multiplay/mark_position", CODEC);

    @Override
    public MessageType<MarkPositionMessage> messageType() {
        return TYPE;
    }
}
