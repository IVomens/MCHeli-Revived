package com.ivomens.mcheli.gametest.compat;

import net.minecraft.gametest.framework.TestFunction;

/**
 * What the game tests read from vanilla's test functions; this is the 1.20.1 half (docs/PORT_1_20_1.md §5.8).
 * {@code TestFunction} is a record on 1.21.1 ({@code batchName()}) and a class on 1.20.1 ({@code getBatchName()}).
 */
public final class TestFunctions {

    private TestFunctions() {
    }

    public static String batchName(TestFunction test) {
        return test.getBatchName();
    }
}
