package com.ivomens.mcheli.fabric.mixin.compat;

import com.ivomens.mcheli.fabric.FabricPackHelper;
import com.ivomens.mcheli.fabric.extension.HiddenPack;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * NeoForge's {@code Pack.isHidden}: true for the packs whose metadata MCHeli made hidden. 1.20.5+ packs keep their
 * {@code Pack.Metadata}; 1.20.1 packs copy the fields of the {@code Pack.Info} they are made from, so whether that
 * info was marked hidden is remembered when the pack is constructed. This is the 1.20.1 half.
 */
@Mixin(Pack.class)
abstract class PackMixin implements HiddenPack {

    @Unique
    private boolean mcheli$hidden;

    @Inject(method = "<init>", at = @At("TAIL"))
    private void mcheli$rememberHidden(String id, boolean required, Pack.ResourcesSupplier resources,
                                       Component title, Pack.Info info,
                                       PackCompatibility compatibility,
                                       Pack.Position position, boolean fixedPosition,
                                       PackSource source, CallbackInfo ci) {
        this.mcheli$hidden = FabricPackHelper.isHidden(info);
    }

    @Override
    public boolean mcheli$isHidden() {
        return this.mcheli$hidden;
    }
}
