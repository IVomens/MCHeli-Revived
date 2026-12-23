package com.ivomens.mcheli.gametest.compat.mixin;

import net.minecraft.server.level.ChunkMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The server's view distance as a level's {@code ChunkMap} has it, for {@link TrackedEntityViewMixin}. */
@Mixin(ChunkMap.class)
interface ChunkMapAccess {

    @Accessor("viewDistance")
    int mcheli$serverViewDistance();
}
