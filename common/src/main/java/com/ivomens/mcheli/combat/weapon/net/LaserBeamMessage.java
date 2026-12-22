package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.world.phys.Vec3;

/**
 * Draws a laser beam, with impact sparks when it hit something. Purely cosmetic: the damage is dealt
 * on the server by {@link com.ivomens.mcheli.weapon.LaserWeapon}.
 */
public record LaserBeamMessage(Vec3 source, Vec3 target, LaserBeamStyle style, boolean hitSomething)
        implements ClientboundMessage {

    private static final WireCodec<LaserBeamMessage> CODEC = WireCodec.composite(
            WireCodec.VEC3, LaserBeamMessage::source,
            WireCodec.VEC3, LaserBeamMessage::target,
            LaserBeamStyle.CODEC, LaserBeamMessage::style,
            WireCodec.BOOL, LaserBeamMessage::hitSomething,
            LaserBeamMessage::new);

    public static final MessageType<LaserBeamMessage> TYPE = MessageType.clientbound("combat/laser_beam", CODEC);

    @Override
    public MessageType<LaserBeamMessage> messageType() {
        return TYPE;
    }
}
