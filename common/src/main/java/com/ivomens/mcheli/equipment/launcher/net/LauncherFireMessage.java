package com.ivomens.mcheli.equipment.launcher.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.world.phys.Vec3;

/**
 * Fires the launcher in the sender's hand at a locked target ({@code -1} for none), in a weapon mode,
 * from the eye position the client saw.
 */
public record LauncherFireMessage(int targetId, int mode, Vec3 pos) implements ServerboundMessage {

    private static final WireCodec<LauncherFireMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, LauncherFireMessage::targetId,
            WireCodec.VAR_INT, LauncherFireMessage::mode,
            WireCodec.VEC3, LauncherFireMessage::pos,
            LauncherFireMessage::new);

    public static final MessageType<LauncherFireMessage> TYPE = MessageType.serverbound("lweapon/fire", CODEC);

    @Override
    public MessageType<LauncherFireMessage> messageType() {
        return TYPE;
    }
}
