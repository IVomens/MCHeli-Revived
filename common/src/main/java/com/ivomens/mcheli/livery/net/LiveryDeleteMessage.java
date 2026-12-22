package com.ivomens.mcheli.livery.net;

import com.ivomens.mcheli.livery.Livery;
import com.ivomens.mcheli.livery.LiveryManager;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Deletes a livery; the reply is a fresh list for {@code vehicleType}, the type the screen shows. */
public record LiveryDeleteMessage(String liveryId, String vehicleType) implements ServerboundMessage {

    private static final WireCodec<LiveryDeleteMessage> CODEC = WireCodec.composite(
            WireCodec.utf(Livery.ID_LENGTH), LiveryDeleteMessage::liveryId,
            WireCodec.utf(LiveryManager.MAX_TEXT_LENGTH), LiveryDeleteMessage::vehicleType,
            LiveryDeleteMessage::new);

    public static final MessageType<LiveryDeleteMessage> TYPE = MessageType.serverbound("livery/delete", CODEC);

    @Override
    public MessageType<LiveryDeleteMessage> messageType() {
        return TYPE;
    }
}
