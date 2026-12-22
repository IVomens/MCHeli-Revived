package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Refills one weapon of the sender's aircraft from the aircraft's inventory. */
public record ResupplyMessage(int aircraftId, int weaponId) implements ServerboundMessage {

    private static final WireCodec<ResupplyMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, ResupplyMessage::aircraftId,
            WireCodec.VAR_INT, ResupplyMessage::weaponId,
            ResupplyMessage::new);

    public static final MessageType<ResupplyMessage> TYPE = MessageType.serverbound("aircraft/resupply", CODEC);

    @Override
    public MessageType<ResupplyMessage> messageType() {
        return TYPE;
    }
}
