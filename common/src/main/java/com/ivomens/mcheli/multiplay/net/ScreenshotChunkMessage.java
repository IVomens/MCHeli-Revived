package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * One piece of a screenshot an operator asked for, starting at {@code offset} of {@code totalSize}
 * bytes. Unrequested uploads are refused.
 */
public record ScreenshotChunkMessage(int offset, int totalSize, byte[] data) implements ServerboundMessage {

    /** Largest piece a client sends. */
    public static final int MAX_CHUNK = 32 * 1024;
    /** Largest screenshot the server accepts. */
    public static final int MAX_TOTAL = 16 * 1024 * 1024;

    private static final WireCodec<ScreenshotChunkMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, ScreenshotChunkMessage::offset,
            WireCodec.VAR_INT, ScreenshotChunkMessage::totalSize,
            WireCodec.bytes(MAX_CHUNK), ScreenshotChunkMessage::data,
            ScreenshotChunkMessage::new);

    public static final MessageType<ScreenshotChunkMessage> TYPE =
            MessageType.serverbound("multiplay/screenshot_chunk", CODEC);

    @Override
    public MessageType<ScreenshotChunkMessage> messageType() {
        return TYPE;
    }
}
