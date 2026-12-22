package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.PackHelper;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.world.flag.FeatureFlagSet;

/**
 * The metadata of MCHeli's built-in packs (add-ons, generated recipes, legacy models), hidden from the pack screens
 * like on NeoForge. Minecraft 1.20.1 has {@code Pack.Info} where 1.21.1 has {@code Pack.Metadata}, and the hidden
 * flag is Forge's own; the pack matches the running game's formats, so it is never reported as incompatible.
 */
public class ForgePackHelper implements PackHelper {

    @Override
    public Pack.Info hiddenPackMetadata(Component description) {
        return new Pack.Info(description,
                SharedConstants.getCurrentVersion().getPackVersion(PackType.SERVER_DATA),
                SharedConstants.getCurrentVersion().getPackVersion(PackType.CLIENT_RESOURCES),
                FeatureFlagSet.of(), true);
    }
}
