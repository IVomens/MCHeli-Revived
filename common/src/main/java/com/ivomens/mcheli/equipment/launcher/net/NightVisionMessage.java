package com.ivomens.mcheli.equipment.launcher.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Turns the launcher sight's night vision on or off. */
public record NightVisionMessage(boolean on) implements ServerboundMessage {

    private static final WireCodec<NightVisionMessage> CODEC = WireCodec.composite(
            WireCodec.BOOL, NightVisionMessage::on,
            NightVisionMessage::new);

    public static final MessageType<NightVisionMessage> TYPE = MessageType.serverbound("lweapon/night_vision", CODEC);

    @Override
    public MessageType<NightVisionMessage> messageType() {
        return TYPE;
    }
}
