package com.ivomens.mcheli.multiplay.net;

import com.ivomens.mcheli.compat.WireCodecs;
import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.network.chat.Component;

/** A title message from {@code /mcheli title}, shown for {@code showTime} ticks at {@code position}. */
public record TitleMessage(Component text, int showTime, int position) implements ClientboundMessage {

    private static final WireCodec<TitleMessage> CODEC = WireCodec.composite(
            WireCodecs.COMPONENT, TitleMessage::text,
            WireCodec.VAR_INT, TitleMessage::showTime,
            WireCodec.VAR_INT, TitleMessage::position,
            TitleMessage::new);

    public static final MessageType<TitleMessage> TYPE = MessageType.clientbound("multiplay/title", CODEC);

    @Override
    public MessageType<TitleMessage> messageType() {
        return TYPE;
    }
}
