package com.ivomens.mcheli.equipment.gltd.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Switches the camera mode of the laser designator the sender operates. */
public record GltdCameraModeMessage(int mode) implements ServerboundMessage {

    private static final WireCodec<GltdCameraModeMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, GltdCameraModeMessage::mode,
            GltdCameraModeMessage::new);

    public static final MessageType<GltdCameraModeMessage> TYPE = MessageType.serverbound("gltd/camera_mode", CODEC);

    @Override
    public MessageType<GltdCameraModeMessage> messageType() {
        return TYPE;
    }
}
