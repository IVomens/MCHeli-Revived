package com.ivomens.mcheli.combat.weapon.net;

import com.ivomens.mcheli.networking.ClientboundMessage;
import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.codec.WireCodec;

import java.util.List;

/** The ammunition of every weapon of an aircraft, in weapon order. */
public record AllAmmoCountsMessage(int aircraftId, List<AmmoCount> counts) implements ClientboundMessage {

    public static final int MAX_WEAPONS = 256;

    private static final WireCodec<AllAmmoCountsMessage> CODEC = WireCodec.composite(
            WireCodec.VAR_INT, AllAmmoCountsMessage::aircraftId,
            WireCodec.list(AmmoCount.CODEC, MAX_WEAPONS), AllAmmoCountsMessage::counts,
            AllAmmoCountsMessage::new);

    public static final MessageType<AllAmmoCountsMessage> TYPE =
            MessageType.clientbound("combat/all_ammo_counts", CODEC);

    public AllAmmoCountsMessage {
        counts = List.copyOf(counts);
    }

    @Override
    public MessageType<AllAmmoCountsMessage> messageType() {
        return TYPE;
    }
}
