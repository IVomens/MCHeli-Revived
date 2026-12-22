package com.ivomens.mcheli.compat;

import com.ivomens.mcheli.networking.codec.WireCodec;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;

/**
 * Network codecs of values whose encoding differs between Minecraft versions, for message records
 * (docs/PORT_1_20_1.md, "WireCodec"). The bytes are each version's own, as vanilla sends the same value.
 *
 * <p>Minecraft 1.21.1: a {@link Component} is written with {@code ComponentSerialization.TRUSTED_STREAM_CODEC}
 * (NBT), which needs the registry access of the {@link RegistryFriendlyByteBuf} the payload transport hands every
 * message codec.
 */
public final class WireCodecs {

    /** A chat component from a trusted source (the server), styles and all. */
    public static final WireCodec<Component> COMPONENT = new ComponentCodec();

    private WireCodecs() {
    }

    private static final class ComponentCodec implements WireCodec<Component> {

        @Override
        public void encode(FriendlyByteBuf buf, Component value) {
            ComponentSerialization.TRUSTED_STREAM_CODEC.encode((RegistryFriendlyByteBuf) buf, value);
        }

        @Override
        public Component decode(FriendlyByteBuf buf) {
            return ComponentSerialization.TRUSTED_STREAM_CODEC.decode((RegistryFriendlyByteBuf) buf);
        }
    }
}
