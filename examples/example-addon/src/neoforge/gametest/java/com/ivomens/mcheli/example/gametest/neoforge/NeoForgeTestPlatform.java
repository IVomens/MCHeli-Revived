package com.ivomens.mcheli.example.gametest.neoforge;

import com.ivomens.mcheli.example.gametest.ExampleTestPlatform;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

import java.nio.file.Path;

/** {@link ExampleTestPlatform} on NeoForge 1.21.1. */
public final class NeoForgeTestPlatform implements ExampleTestPlatform {

    @Override
    public Path modFile(String modId) {
        return ModList.get().getModFileById(modId).getFile().getFilePath();
    }

    @Override
    public ServerPlayer mockPlayer(GameTestHelper helper) {
        return helper.makeMockServerPlayerInLevel();
    }
}
