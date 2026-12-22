package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** An operator asked for the player's screen; the client answers with {@link ScreenshotChunkMessage}s. */
public record ScreenshotRequestMessage() implements ClientboundMessage {

    private static final WireCodec<ScreenshotRequestMessage> CODEC =
            WireCodec.unit(new ScreenshotRequestMessage());

    public static final MessageType<ScreenshotRequestMessage> TYPE =
            MessageType.clientbound("multiplay/screenshot_request", CODEC);

    @Override
    public MessageType<ScreenshotRequestMessage> messageType() {
        return TYPE;
    }
}
