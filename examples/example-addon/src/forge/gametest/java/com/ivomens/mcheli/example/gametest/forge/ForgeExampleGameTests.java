package com.ivomens.mcheli.example.gametest.forge;

import com.ivomens.mcheli.example.ExampleAddon;
import com.ivomens.mcheli.example.gametest.ExampleGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;

import java.util.List;

/**
 * Registers the example addon's game tests with Forge, which collects them while {@code mcheli_example} is in
 * {@code forge.enabledGameTestNamespaces} (the build's game test run).
 */
@GameTestHolder(ExampleAddon.MOD_ID)
@Mod.EventBusSubscriber(modid = "mcheli_example_test")
public final class ForgeExampleGameTests {

    private ForgeExampleGameTests() {
    }

    @GameTestGenerator
    public static List<TestFunction> all() {
        return ExampleGameTests.all();
    }

    /**
     * Forge 1.20.1's game test server plays in the world of its server.properties, which the build writes as vanilla's
     * test level (as for MCHeli's own game tests, forge/build.gradle); its game rules are set here as
     * {@code GameTestServer.create} sets them: no mob spawning, no weather cycle.
     */
    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        if (Boolean.getBoolean("forge.gameTestServer")) {
            GameRules rules = event.getServer().getGameRules();
            rules.getRule(GameRules.RULE_DOMOBSPAWNING).set(false, event.getServer());
            rules.getRule(GameRules.RULE_WEATHER_CYCLE).set(false, event.getServer());
        }
    }
}
