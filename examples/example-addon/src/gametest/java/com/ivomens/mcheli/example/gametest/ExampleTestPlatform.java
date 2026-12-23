package com.ivomens.mcheli.example.gametest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

import java.nio.file.Path;
import java.util.ServiceLoader;

/**
 * What the example addon's game tests need of the loader, provided by its game test glue through
 * {@code META-INF/services} ({@code src/neoforge/gametest}, {@code src/forge/gametest}).
 */
public interface ExampleTestPlatform {

    ExampleTestPlatform INSTANCE = ServiceLoader.load(ExampleTestPlatform.class,
                    ExampleTestPlatform.class.getClassLoader()).findFirst()
            .orElseThrow(() -> new IllegalStateException("No ExampleTestPlatform in META-INF/services"));

    /** The file a mod was loaded from, as the loader's mod list has it. */
    Path modFile(String modId);

    /**
     * A creative player without a client, joined to the test's level: {@code GameTestHelper.makeMockServerPlayerInLevel}
     * where the loader's networking accepts its connection.
     */
    ServerPlayer mockPlayer(GameTestHelper helper);
}
