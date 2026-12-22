package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Scoreboard screen: switches PvP on or off for the whole server; operators only. */
public record TogglePvpMessage() implements ServerboundMessage {

    private static final WireCodec<TogglePvpMessage> CODEC = WireCodec.unit(new TogglePvpMessage());

    public static final MessageType<TogglePvpMessage> TYPE = MessageType.serverbound("multiplay/toggle_pvp", CODEC);

    @Override
    public MessageType<TogglePvpMessage> messageType() {
        return TYPE;
    }
}
