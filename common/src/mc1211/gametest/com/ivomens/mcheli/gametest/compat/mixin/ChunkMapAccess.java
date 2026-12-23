package com.ivomens.mcheli.gametest.compat.mixin;

import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * The server's view distance as a level's {@code ChunkMap} has it, for the 1.20.1 {@code TrackedEntityViewMixin};
 * 1.21.1 needs none. This is the 1.21.1 half, which is not applied (1.21.1's game test mixin config lists none).
 */
@Mixin(ChunkMap.class)
interface ChunkMapAccess {

    @Accessor("serverViewDistance")
    int mcheli$serverViewDistance();
}
