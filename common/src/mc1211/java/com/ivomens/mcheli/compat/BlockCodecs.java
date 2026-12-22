package com.ivomens.mcheli.compat;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

import java.util.function.Function;

/**
 * The codecs a block class returns from {@code codec()}; this is the 1.21.1 half (docs/PORT_1_20_1.md §5.2).
 * 1.21.1 has block codecs (since 1.20.3) and builds them from {@code Block.simpleCodec} and
 * {@code BlockBehaviour.propertiesCodec}; 1.20.1 has neither and never asks a block for its codec.
 */
public final class BlockCodecs {

    private BlockCodecs() {
    }

    /** The codec of a block made from its properties alone: vanilla's {@code Block.simpleCodec}. */
    public static <B extends Block> MapCodec<B> simple(Function<BlockBehaviour.Properties, B> factory) {
        return Block.simpleCodec(factory);
    }

    /** The properties field of a block codec: vanilla's {@code BlockBehaviour.propertiesCodec}. */
    public static <B extends Block> RecordCodecBuilder<B, BlockBehaviour.Properties> properties() {
        return BlockBehaviour.Properties.CODEC.fieldOf("properties").forGetter(BlockBehaviour::properties);
    }
}
