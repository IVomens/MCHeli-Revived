package com.ivomens.mcheli.compat;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/**
 * The codecs a block class returns from {@code codec()}; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.2).
 * 1.21.1 has block codecs (since 1.20.3); 1.20.1 has none and never asks a block for its codec, so these are
 * built the way 1.21.1 builds them (its properties codec reads and writes nothing either), only to keep the
 * blocks' {@code codec()} the same on both versions.
 */
public final class BlockCodecs {

    private BlockCodecs() {
    }

    /** The codec of a block made from its properties alone: vanilla's {@code Block.simpleCodec} on 1.21.1. */
    public static <B extends Block> MapCodec<B> simple(Function<BlockBehaviour.Properties, B> factory) {
        return RecordCodecBuilder.mapCodec(instance -> instance.group(BlockCodecs.<B>properties()).apply(instance, factory));
    }

    /** The properties field of a block codec: vanilla's {@code BlockBehaviour.propertiesCodec} on 1.21.1. */
    public static <B extends Block> RecordCodecBuilder<B, BlockBehaviour.Properties> properties() {
        return MapCodec.unit(BlockBehaviour.Properties::of).forGetter(BlockBehaviour.Properties::copy);
    }
}
