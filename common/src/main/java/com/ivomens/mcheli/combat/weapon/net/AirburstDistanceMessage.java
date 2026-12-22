package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Sets the airburst distance of the sender's current weapon in the aircraft {@code aircraftId}. */
public record AirburstDistanceMessage(int aircraftId, int distance) implements ServerboundMessage {

    private static final WireCodec<AirburstDistanceMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, AirburstDistanceMessage::aircraftId,
            WireCodec.VAR_INT, AirburstDistanceMessage::distance,
            AirburstDistanceMessage::new);

    public static final MessageType<AirburstDistanceMessage> TYPE =
            MessageType.serverbound("combat/airburst_distance", CODEC);

    @Override
    public MessageType<AirburstDistanceMessage> messageType() {
        return TYPE;
    }
}
