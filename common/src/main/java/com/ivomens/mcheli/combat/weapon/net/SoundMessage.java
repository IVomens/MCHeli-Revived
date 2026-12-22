package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.world.phys.Vec3;

/** Plays a sound event, by id, at a position; {@code distort} randomises the pitch a little. */
public record SoundMessage(float x, float y, float z, String sound, boolean distort) implements ClientboundMessage {

    private static final int MAX_SOUND_LENGTH = 256;

    private static final WireCodec<SoundMessage> CODEC = WireCodec.composite(
            WireCodec.FLOAT, SoundMessage::x,
            WireCodec.FLOAT, SoundMessage::y,
            WireCodec.FLOAT, SoundMessage::z,
            WireCodec.utf(MAX_SOUND_LENGTH), SoundMessage::sound,
            WireCodec.BOOL, SoundMessage::distort,
            SoundMessage::new);

    public static final MessageType<SoundMessage> TYPE = MessageType.clientbound("combat/sound", CODEC);

    public static SoundMessage at(Vec3 pos, String sound, boolean distort) {
        return new SoundMessage((float) pos.x, (float) pos.y, (float) pos.z, sound, distort);
    }

    @Override
    public MessageType<SoundMessage> messageType() {
        return TYPE;
    }
}
