package com.ivomens.mcheli.gametest.forge;

import com.ivomens.mcheli.gametest.GameTestHooks;
import com.ivomens.mcheli.gametest.McheliGameTests;
import net.minecraft.gametest.framework.GameTestGenerator;
import net.minecraft.gametest.framework.TestFunction;
import net.minecraft.world.level.GameRules;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;

/**
 * Registers the shared game tests with Forge's game test framework and passes the game events they listen to on to
 * {@link GameTestHooks}, as {@code NeoForgeGameTests}. The subscribers are added after the mod's own listeners, so
 * they run after the common hooks of the same event.
 */
@GameTestHolder("mcheli")
@PrefixGameTestTemplate(false)
@Mod.EventBusSubscriber(modid = "mcheli")
public final class ForgeGameTests {

    private ForgeGameTests() {
    }

    @GameTestGenerator
    public static List<TestFunction> allTests() {
        return McheliGameTests.all();
    }

    /**
     * Forge 1.20.1's game test server plays in a world made from its server.properties, which the build writes as
     * vanilla's test level (forge/build.gradle); the game rules of that level are set here, as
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

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            GameTestHooks.onServerTickStart();
        } else {
            GameTestHooks.onServerTickEnd();
        }
    }

    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            GameTestHooks.onLevelTickStart(event.level);
        } else {
            GameTestHooks.onLevelTickEnd(event.level);
        }
    }

    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        GameTestHooks.onEntityJoinLevel(event.getEntity(), event.getLevel());
    }
}
