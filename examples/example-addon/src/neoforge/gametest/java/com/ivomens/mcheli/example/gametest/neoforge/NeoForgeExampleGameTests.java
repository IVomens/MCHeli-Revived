package com.ivomens.mcheli.example.gametest.neoforge;

import com.ivomens.mcheli.example.ExampleAddon;
import com.ivomens.mcheli.example.gametest.ExampleGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.neoforged.neoforge.gametest.GameTestHolder;

import java.util.List;

/**
 * Registers the example addon's game tests with NeoForge, which collects them while {@code mcheli_example} is in
 * {@code neoforge.enabledGameTestNamespaces} (the build's game test run).
 */
@GameTestHolder(ExampleAddon.MOD_ID)
public final class NeoForgeExampleGameTests {

    private NeoForgeExampleGameTests() {
    }

    @GameTestGenerator
    public static List<TestFunction> all() {
        return ExampleGameTests.all();
    }
}
