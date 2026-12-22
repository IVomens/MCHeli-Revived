package com.ivomens.mcheli.fabric;

import com.ivomens.mcheli.platform.NetworkHelper.PayloadSpec;
import com.ivomens.mcheli.platform.Payload;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * An MCHeli payload as a vanilla {@link CustomPacketPayload}: the payload and the vanilla type of its id. Its
 * stream codec calls the payload spec's encoder and decoder on the {@link RegistryFriendlyByteBuf} vanilla hands
 * it, which is a {@code FriendlyByteBuf}, so nothing is wrapped or copied and the bytes after the id are the
 * spec's. The NeoForge glue has the same class ({@code neoforge.WirePayload}); a loader for another Minecraft
 * version frames the spec's bytes in its own channel instead.
 */
record WirePayload(CustomPacketPayload.Type<WirePayload> type, Payload payload) implements CustomPacketPayload {

    /** The stream codec of one payload type, registered with the loader's payload registrar. */
    static <T extends Payload> StreamCodec<RegistryFriendlyByteBuf, WirePayload> codec(
            CustomPacketPayload.Type<WirePayload> type, PayloadSpec<T> spec) {
        return new StreamCodec<>() {
            @Override
            public WirePayload decode(RegistryFriendlyByteBuf buf) {
                return new WirePayload(type, spec.decoder().apply(buf));
            }

            @Override
            @SuppressWarnings("unchecked")
            public void encode(RegistryFriendlyByteBuf buf, WirePayload wire) {
                spec.encoder().accept(buf, (T) wire.payload());
            }
        };
    }
}
