package com.ivomens.mcheli.example;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;

/** Reads the settings of the addon's behaviours from their NBT with a codec. */
public final class ExampleCodecs {

    private ExampleCodecs() {
    }

    /**
     * The settings in {@code tag}; throws {@link IllegalArgumentException} with the codec's message when they are not
     * valid. Written with {@code result()} and {@code error()}, which every DataFixerUpper that Minecraft ships has
     * ({@code getOrThrow} takes other arguments on 1.20.1 than on 1.21.1).
     */
    public static <T> T decode(Codec<T> codec, CompoundTag tag) {
        DataResult<T> result = codec.parse(NbtOps.INSTANCE, tag);
        return result.result().orElseThrow(() -> new IllegalArgumentException(
                result.error().map(error -> error.message()).orElse("not valid")));
    }
}
