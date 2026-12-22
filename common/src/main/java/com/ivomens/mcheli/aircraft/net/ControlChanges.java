package com.ivomens.mcheli.aircraft.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

/** One-off requests of a control tick; {@code NONE} asks for nothing. */
public record ControlChanges(ControlInput.UnmountAction unmount, ControlInput.VtolSwitch vtol,
                             ControlInput.ModeSwitch mode, ControlInput.HatchSwitch hatch, ControlInput.GearSwitch gear,
                             ControlInput.RackAction rack) {

    public static final WireCodec<ControlChanges> CODEC = WireCodec.composite(
            WireCodec.enumOf(ControlInput.UnmountAction.class), ControlChanges::unmount,
            WireCodec.enumOf(ControlInput.VtolSwitch.class), ControlChanges::vtol,
            WireCodec.enumOf(ControlInput.ModeSwitch.class), ControlChanges::mode,
            WireCodec.enumOf(ControlInput.HatchSwitch.class), ControlChanges::hatch,
            WireCodec.enumOf(ControlInput.GearSwitch.class), ControlChanges::gear,
            WireCodec.enumOf(ControlInput.RackAction.class), ControlChanges::rack,
            ControlChanges::new);
}
