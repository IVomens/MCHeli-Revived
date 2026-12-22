package com.ivomens.mcheli.equipment.launcher.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Reloads the launcher in the sender's hand. */
public record LauncherReloadMessage() implements ServerboundMessage {

    private static final WireCodec<LauncherReloadMessage> CODEC =
            WireCodec.unit(new LauncherReloadMessage());

    public static final MessageType<LauncherReloadMessage> TYPE = MessageType.serverbound("lweapon/reload", CODEC);

    @Override
    public MessageType<LauncherReloadMessage> messageType() {
        return TYPE;
    }
}
