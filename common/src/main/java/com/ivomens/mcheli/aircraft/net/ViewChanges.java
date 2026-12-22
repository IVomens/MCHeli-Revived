package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/**
 * Camera and sensor requests: a camera mode other than {@code NORMAL} switches to it; free look and
 * radar are 0 for no change, 1 for on and 2 for off.
 */
public record ViewChanges(ControlInput.CameraMode camera, byte freeLook, byte radar) {

    public static final WireCodec<ViewChanges> CODEC = WireCodec.composite(
            WireCodec.enumOf(ControlInput.CameraMode.class), ViewChanges::camera,
            WireCodec.BYTE, ViewChanges::freeLook,
            WireCodec.BYTE, ViewChanges::radar,
            ViewChanges::new);
}
