package com.ivomens.mcheli.example.gametest;

import com.ivomens.mcheli.example.ExampleAddon;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.gametest.framework.TestFunction;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Every game test of the example addon, for the loader's game test glue to register ({@code src/neoforge/gametest}
 * on NeoForge 1.21.1, {@code src/forge/gametest} on Forge and NeoForge 1.20.1): the same tests, with the same names,
 * on every Minecraft version and loader. All of them use the empty structure {@code mcheli_example:empty}; what they
 * need of the loader comes from {@link ExampleTestPlatform}.
 */
public final class ExampleGameTests {

    /** Vanilla's batch for tests that name none. */
    static final String DEFAULT_BATCH = "defaultBatch";
    private static final String EMPTY = ExampleAddon.MOD_ID + ":empty";

    private ExampleGameTests() {
    }

    public static List<TestFunction> all() {
        List<TestFunction> tests = new ArrayList<>();
        tests.addAll(ExampleAddonGameTests.tests());
        tests.addAll(ExampleAirspaceGameTests.tests());
        tests.addAll(ExampleExtensionGameTests.tests());
        tests.addAll(ExampleHudWidgetGameTests.tests());
        tests.addAll(ExampleTargetGameTests.tests());
        tests.addAll(ExampleVehicleActionTests.tests());
        tests.addAll(ExampleWeaponGameTests.tests());
        return tests;
    }

    /** A test of the default batch; see {@link #test(String, Class, String, int, Consumer)}. */
    static TestFunction test(Class<?> owner, String name, int timeoutTicks, Consumer<GameTestHelper> body) {
        return test(DEFAULT_BATCH, owner, name, timeoutTicks, body);
    }

    /**
     * A test named {@code <class>.<name>} in lower case, as a {@code @GameTest} method of that name would be, in the
     * empty structure, required, with no set-up ticks.
     */
    static TestFunction test(String batch, Class<?> owner, String name, int timeoutTicks,
                             Consumer<GameTestHelper> body) {
        String testName = owner.getSimpleName().toLowerCase(Locale.ROOT) + "." + name.toLowerCase(Locale.ROOT);
        return new TestFunction(batch, testName, EMPTY, timeoutTicks, 0, true, body);
    }
}
