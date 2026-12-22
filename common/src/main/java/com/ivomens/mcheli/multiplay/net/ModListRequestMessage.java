package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** An operator asked for the player's mod list; the answer carries {@code requestId} back. */
public record ModListRequestMessage(int requestId) implements ClientboundMessage {

    private static final WireCodec<ModListRequestMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, ModListRequestMessage::requestId,
            ModListRequestMessage::new);

    public static final MessageType<ModListRequestMessage> TYPE =
            MessageType.clientbound("multiplay/mod_list_request", CODEC);

    @Override
    public MessageType<ModListRequestMessage> messageType() {
        return TYPE;
    }
}
