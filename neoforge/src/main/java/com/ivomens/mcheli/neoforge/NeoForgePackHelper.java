package com.ivomens.mcheli.neoforge;

import com.ivomens.mcheli.datalayout.TagConvention;
import com.ivomens.mcheli.platform.PackHelper;
import net.minecraft.server.packs.repository.Pack;

public class NeoForgePackHelper implements PackHelper {

    /** NeoForge's metadata has a hidden flag. */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T hidden(T metadata) {
        Pack.Metadata visible = (Pack.Metadata) metadata;
        return (T) new Pack.Metadata(visible.description(), visible.compatibility(), visible.requestedFeatures(),
                visible.overlays(), true);
    }

    @Override
    public TagConvention tagConvention() {
        return TagConvention.FORGE;
    }
}
