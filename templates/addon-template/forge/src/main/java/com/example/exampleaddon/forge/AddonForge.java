package com.example.exampleaddon.forge;

import com.example.exampleaddon.AddonCommon;
import net.minecraftforge.fml.common.Mod;

/**
 * The Forge entry point (Minecraft 1.20.1; the same jar runs on NeoForge's 1.20.1 fork). MCHeli is a required
 * dependency (mods.toml), so it is loaded first.
 */
@Mod(AddonCommon.MOD_ID)
public final class AddonForge {

    public AddonForge() {
        AddonCommon.init();
    }
}
