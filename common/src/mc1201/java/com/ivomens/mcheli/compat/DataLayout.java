package com.ivomens.mcheli.compat;

import com.google.gson.JsonElement;
import com.ivomens.mcheli.datalayout.DataDowngrade;
import com.ivomens.mcheli.platform.Services;

/**
 * Where data files lie in a data pack and how they are written. Our resources, the recipes the mod generates and the
 * recipes it converts from 1.12 content packs are written in 1.21's layout (singular folders such as {@code recipe/},
 * results as {@code {"id": ...}}, common tags as {@code c:ingots/iron}); 1.20.1 reads the older layout of pack
 * format 15 ({@code datalayout.DataDowngrade}). The build rewrites our resources for 1.20.1; this seam rewrites what
 * the mod writes or serves at run time. This is the 1.20.1 half: plural folders, {@code {"item": ...}} results and
 * the loader's common tag names.
 */
public final class DataLayout {

    private DataLayout() {
    }

    /** Where this version reads a data file written at {@code path} (inside its namespace) in 1.21's layout. */
    public static String dataPath(String path) {
        return DataDowngrade.olderPath(path);
    }

    /** Where a data file this version reads at {@code path} lies in a pack written in 1.21's layout. */
    public static String authoredPath(String path) {
        return DataDowngrade.newerPath(path);
    }

    /** A data file written in 1.21's layout at {@code path}, as this version reads it. */
    public static JsonElement dataJson(String path, JsonElement json) {
        return DataDowngrade.olderJson(path, json, Services.PACKS.tagConvention());
    }
}
