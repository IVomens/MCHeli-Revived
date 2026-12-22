package com.ivomens.mcheli.compat;

import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;

/**
 * Network codecs of values whose encoding differs between Minecraft versions, for message records
 * (docs/PORT_1_20_1.md, "WireCodec"). The bytes are each version's own, as vanilla sends the same value.
 *
 * <p>Minecraft 1.20.1: a {@link Component} is written as JSON with {@link FriendlyByteBuf#writeComponent}, as
 * vanilla's own packets do; it needs no registry access.
 */
public final class WireCodecs {

    /** A chat component from a trusted source (the server), styles and all. */
    public static final WireCodec<Component> COMPONENT = new ComponentCodec();

    private WireCodecs() {
    }

    private static final class ComponentCodec implements WireCodec<Component> {

        @Override
        public void encode(FriendlyByteBuf buf, Component value) {
            buf.writeComponent(value);
        }

        @Override
        public Component decode(FriendlyByteBuf buf) {
            return buf.readComponent();
        }
    }
}
