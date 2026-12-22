package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.UUID;

/**
 * A wingman following the player's aircraft. {@code attackMode} is a code of
 * {@link com.ivomens.mcheli.core.wingman.brain.AttackMode}; {@code weaponType} is empty when any weapon may be used.
 */
public record WingmanView(UUID id, String name, int slot, String state, int attackMode, String weaponType) {

    public static final WireCodec<WingmanView> CODEC = WireCodec.composite(
            WireCodec.UUID, WingmanView::id,
            WingmanCodecs.NAME, WingmanView::name,
            WireCodec.INT, WingmanView::slot,
            WingmanCodecs.STATE, WingmanView::state,
            WireCodec.INT, WingmanView::attackMode,
            WingmanCodecs.STATE, WingmanView::weaponType,
            WingmanView::new);

    public WingmanView withAttackMode(int mode) {
        return new WingmanView(this.id, this.name, this.slot, this.state, mode, this.weaponType);
    }
}
