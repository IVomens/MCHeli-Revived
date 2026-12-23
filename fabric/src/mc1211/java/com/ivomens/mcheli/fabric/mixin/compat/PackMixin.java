package com.ivomens.mcheli.fabric.mixin.compat;

import com.ivomens.mcheli.fabric.FabricPackHelper;
import com.ivomens.mcheli.fabric.extension.HiddenPack;
import net.minecraft.server.packs.repository.Pack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/**
 * NeoForge's {@code Pack.isHidden}: true for the packs whose metadata MCHeli made hidden. 1.20.5+ packs keep their
 * {@code Pack.Metadata}; 1.20.1 packs copy the fields of the {@code Pack.Info} they are made from. This is the 1.21.1
 * half.
 */
@Mixin(Pack.class)
abstract class PackMixin implements HiddenPack {

    @Shadow
    @Final
    private Pack.Metadata metadata;

    @Override
    public boolean mcheli$isHidden() {
        return FabricPackHelper.isHidden(this.metadata);
    }
}
