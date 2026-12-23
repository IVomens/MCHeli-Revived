package com.ivomens.mcheli.test;

import net.minecraft.network.FriendlyByteBuf;

/**
 * How the running Minecraft version's vanilla code writes and reads a value: the reference the unit tests compare the
 * mod's codecs with. Built only by {@code test.compat.VanillaCodecs}, which takes vanilla's {@code StreamCodec}s on
 * 1.21.1 and {@link FriendlyByteBuf}'s own readers and writers on 1.20.1.
 */
public interface VanillaCodec<T> {

    void encode(FriendlyByteBuf buf, T value);

    T decode(FriendlyByteBuf buf);
}
