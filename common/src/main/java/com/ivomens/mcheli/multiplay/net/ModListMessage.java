package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.List;

/**
 * A chunk of the sender's mod list, answering request {@code requestId}. The first chunk of a list
 * gets a header line naming the player when it is shown.
 */
public record ModListMessage(int requestId, boolean firstChunk, List<String> lines) implements ServerboundMessage {

    public static final int MAX_LINES = 512;
    public static final int MAX_LINE_LENGTH = 4096;

    private static final WireCodec<ModListMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, ModListMessage::requestId,
            WireCodec.BOOL, ModListMessage::firstChunk,
            WireCodec.list(WireCodec.utf(MAX_LINE_LENGTH), MAX_LINES), ModListMessage::lines,
            ModListMessage::new);

    public static final MessageType<ModListMessage> TYPE = MessageType.serverbound("multiplay/mod_list", CODEC);

    public ModListMessage {
        lines = List.copyOf(lines);
    }

    @Override
    public MessageType<ModListMessage> messageType() {
        return TYPE;
    }
}
