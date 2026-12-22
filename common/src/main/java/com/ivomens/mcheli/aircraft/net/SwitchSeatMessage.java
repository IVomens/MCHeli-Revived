package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Moves the sender to the next or the previous free seat of their aircraft. */
public record SwitchSeatMessage(boolean next) implements ServerboundMessage {

    private static final WireCodec<SwitchSeatMessage> CODEC = WireCodec.composite(
            WireCodec.BOOL, SwitchSeatMessage::next,
            SwitchSeatMessage::new);

    public static final MessageType<SwitchSeatMessage> TYPE = MessageType.serverbound("aircraft/switch_seat", CODEC);

    @Override
    public MessageType<SwitchSeatMessage> messageType() {
        return TYPE;
    }
}
