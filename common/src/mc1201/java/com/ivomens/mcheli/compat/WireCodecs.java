package com.ivomens.mcheli.compat;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

/**
 * The wire encoding of values that Minecraft versions write differently, for the message codecs of
 * {@code networking.codec.WireCodec} (docs/PORT_1_20_1.md, "WireCodec"). The bytes are each version's own, as
 * vanilla sends the same value. Plain methods rather than codecs: the codecs are built in {@code networking},
 * which depends on this package and not the other way round.
 *
 * <p>Minecraft 1.20.1: a {@link Component} is written as JSON with {@link FriendlyByteBuf#writeComponent}, as
 * vanilla's own packets do; it needs no registry access.
 */
public final class WireCodecs {

    private WireCodecs() {
    }

    /** Writes a chat component from a trusted source (the server), styles and all. */
    public static void writeComponent(FriendlyByteBuf buf, Component value) {
        buf.writeComponent(value);
    }

    /** Reads what {@link #writeComponent} wrote. */
    public static Component readComponent(FriendlyByteBuf buf) {
        return buf.readComponent();
    }
}
