package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** One tick of crew input for the tank the sender controls. */
public record TankControlMessage(ControlInput input) implements ServerboundMessage {

    private static final WireCodec<TankControlMessage> CODEC = WireCodec.composite(
            ControlInput.CODEC, TankControlMessage::input,
            TankControlMessage::new);

    public static final MessageType<TankControlMessage> TYPE = MessageType.serverbound("aircraft/tank_control", CODEC);

    @Override
    public MessageType<TankControlMessage> messageType() {
        return TYPE;
    }
}
