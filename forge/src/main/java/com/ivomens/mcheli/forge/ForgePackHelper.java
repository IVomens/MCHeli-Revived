package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.datalayout.TagConvention;
import com.ivomens.mcheli.platform.PackHelper;
import net.minecraft.server.packs.repository.Pack;

/** MCHeli's built-in packs on Forge 1.20.1, hidden from the pack screens like on NeoForge. */
public class ForgePackHelper implements PackHelper {

    /** Minecraft 1.20.1's pack metadata is {@code Pack.Info}; its hidden flag is Forge's own (the fifth argument). */
    @Override
    @SuppressWarnings("unchecked")
    public <T> T hidden(T metadata) {
        Pack.Info visible = (Pack.Info) metadata;
        return (T) new Pack.Info(visible.description(), visible.dataFormat(), visible.resourceFormat(),
                visible.requestedFeatures(), true);
    }

    @Override
    public TagConvention tagConvention() {
        return TagConvention.FORGE;
    }
}
