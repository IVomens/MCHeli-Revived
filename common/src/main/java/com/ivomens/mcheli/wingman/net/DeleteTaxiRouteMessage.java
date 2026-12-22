package com.ivomens.mcheli.wingman.net;

import com.ivomens.mcheli.networking.MessageType;
import com.ivomens.mcheli.networking.ServerboundMessage;
import com.ivomens.mcheli.networking.codec.WireCodec;

/** Deletes a taxi route; only its owner or an operator may. */
public record DeleteTaxiRouteMessage(String routeId) implements ServerboundMessage {

    private static final WireCodec<DeleteTaxiRouteMessage> CODEC = WireCodec.composite(
            WingmanCodecs.ID, DeleteTaxiRouteMessage::routeId,
            DeleteTaxiRouteMessage::new);

    public static final MessageType<DeleteTaxiRouteMessage> TYPE =
            MessageType.serverbound("wingman/delete_taxi_route", CODEC);

    @Override
    public MessageType<DeleteTaxiRouteMessage> messageType() {
        return TYPE;
    }
}
