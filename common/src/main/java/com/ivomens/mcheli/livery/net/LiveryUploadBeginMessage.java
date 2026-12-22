package com.ivomens.mcheli.livery.net;

import com.ivomens.mcheli.livery.LiveryManager;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Starts a livery upload of {@code totalBytes}; the image follows in {@link LiveryUploadChunkMessage}s. */
public record LiveryUploadBeginMessage(String vehicleType, String name, int totalBytes) implements ServerboundMessage {

    private static final WireCodec<LiveryUploadBeginMessage> CODEC = WireCodec.composite(
            WireCodec.utf(LiveryManager.MAX_TEXT_LENGTH), LiveryUploadBeginMessage::vehicleType,
            WireCodec.utf(LiveryManager.MAX_TEXT_LENGTH), LiveryUploadBeginMessage::name,
            WireCodec.VAR_INT, LiveryUploadBeginMessage::totalBytes,
            LiveryUploadBeginMessage::new);

    public static final MessageType<LiveryUploadBeginMessage> TYPE =
            MessageType.serverbound("livery/upload_begin", CODEC);

    @Override
    public MessageType<LiveryUploadBeginMessage> messageType() {
        return TYPE;
    }
}
