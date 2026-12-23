package com.example.exampleaddon.forge;

import com.example.exampleaddon.AddonCommon;
import com.example.exampleaddon.gametest.AddonGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.List;

/**
 * Registers the addon's game tests with Forge. Forge collects them only when the mod id is in the
 * {@code forge.enabledGameTestNamespaces} system property, which the development runs set; in a player's game this
 * class does nothing.
 */
@GameTestHolder(AddonCommon.MOD_ID)
public final class AddonForgeGameTests {

    private AddonForgeGameTests() {
    }

    @GameTestGenerator
    public static List<TestFunction> tests() {
        return AddonGameTests.all();
    }
}
