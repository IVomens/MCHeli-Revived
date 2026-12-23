package com.ivomens.mcheli.datalayout;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Runs the data layout rewrite over the bundled resources, as the build does for the versions that read the older
 * layout, and checks the result: plural folders, {@code item} results, every common tag a recipe names under the
 * loader's older name and defined by the rewrite's own tag files, the pack format.
 */
class DataDowngradeTest {

    private static final int OLDER_PACK_FORMAT = 15;
    private static final Set<String> NEWER_FOLDERS = Set.of("recipe", "loot_table", "advancement", "function",
            "predicate", "item_modifier", "structure", "tags/block", "tags/item", "tags/entity_type", "tags/fluid",
            "tags/game_event");
    /** The vanilla item tags of 1.20.1 the bundled recipes name. */
    private static final Set<String> VANILLA_ITEM_TAGS = Set.of("minecraft:planks", "minecraft:wool",
            "minecraft:wooden_fences", "minecraft:music_discs");

    private static Path resources() {
        return Path.of(System.getProperty("mcheli.mainResources", "src/main/resources"));
    }

    /** Every file of the bundled resources, rewritten as the build rewrites it: older path to content. */
    private static Map<String, JsonElement> rewrittenData(TagConvention convention) throws IOException {
        Map<String, JsonElement> out = new TreeMap<>();
        Path root = resources();
        List<Path> files;
        try (Stream<Path> walk = Files.walk(root.resolve("data"))) {
            files = new ArrayList<>(walk.filter(Files::isRegularFile).toList());
        }
        files.add(root.resolve("pack.mcmeta"));
        for (Path file : files) {
            String newer = root.relativize(file).toString().replace('\\', '/');
            String older = DataDowngrade.olderResourcePath(newer);
            JsonElement json = null;
            if (newer.endsWith(".json") || newer.endsWith(".mcmeta")) {
                try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                    json = DataDowngrade.olderResourceJson(newer, JsonParser.parseReader(reader), convention,
                            OLDER_PACK_FORMAT);
                }
            }
            out.put(older, json);
        }
        DataDowngrade.commonTagFiles(convention).forEach(out::put);
        return out;
    }

    @ParameterizedTest
    @EnumSource(TagConvention.class)
    void theBundledDataUsesTheOlderFolders(TagConvention convention) throws IOException {
        Map<String, JsonElement> data = rewrittenData(convention);
        for (String path : data.keySet()) {
            if (!path.startsWith("data/")) {
                continue;
            }
            String inNamespace = path.substring(path.indexOf('/', "data/".length()) + 1);
            for (String folder : NEWER_FOLDERS) {
                assertFalse(inNamespace.startsWith(folder + "/"), path);
            }
        }
        assertTrue(data.containsKey("data/mcheli/recipes/fuel.json"));
        assertTrue(data.containsKey("data/mcheli/recipes/charge_fuel.json"));
        assertTrue(data.containsKey("data/mcheli/loot_tables/blocks/charger.json"));
        assertTrue(data.containsKey("data/minecraft/tags/blocks/mineable/pickaxe.json"));
        // dynamic registries keep their folder names: damage types and their tags
        assertTrue(data.containsKey("data/mcheli/damage_type/bullet.json"));
        assertTrue(data.containsKey("data/minecraft/tags/damage_type/is_explosion.json"));
        assertEquals(OLDER_PACK_FORMAT,
                data.get("pack.mcmeta").getAsJsonObject().getAsJsonObject("pack").get("pack_format").getAsInt());
    }

    @ParameterizedTest
    @EnumSource(TagConvention.class)
    void everyBundledRecipeReadsInTheOlderFormat(TagConvention convention) throws IOException {
        Map<String, JsonElement> data = rewrittenData(convention);
        Set<String> defined = definedTags(data);
        int recipes = 0;
        for (Map.Entry<String, JsonElement> file : data.entrySet()) {
            if (!file.getKey().startsWith("data/mcheli/recipes/")) {
                continue;
            }
            recipes++;
            JsonObject recipe = file.getValue().getAsJsonObject();
            String type = recipe.get("type").getAsString();
            if (type.startsWith("minecraft:crafting_shape")) {
                JsonObject result = recipe.getAsJsonObject("result");
                assertFalse(result.has("id"), file.getKey());
                assertTrue(result.get("item").getAsString().startsWith("mcheli:"), file.getKey());
            } else {
                assertTrue(type.startsWith("mcheli:charge_"), file.getKey());
            }
            for (String tag : tags(recipe, new ArrayList<>())) {
                assertTrue(defined.contains(tag) || VANILLA_ITEM_TAGS.contains(tag),
                        file.getKey() + " names the undefined tag " + tag);
            }
        }
        assertEquals(18, recipes);
    }

    @Test
    void theCommonTagsTakeEachLoadersNames() throws IOException {
        JsonObject forge = rewrittenData(TagConvention.FORGE).get("data/mcheli/recipes/fuel.json").getAsJsonObject();
        JsonObject fabric = rewrittenData(TagConvention.FABRIC).get("data/mcheli/recipes/fuel.json").getAsJsonObject();
        assertEquals("forge:ingots/iron", forge.getAsJsonObject("key").getAsJsonObject("I").get("tag").getAsString());
        assertEquals("c:iron_ingots", fabric.getAsJsonObject("key").getAsJsonObject("I").get("tag").getAsString());
        assertEquals("mcheli:fuel", forge.getAsJsonObject("result").get("item").getAsString());
        assertEquals(1, forge.getAsJsonObject("result").get("count").getAsInt());

        assertEquals("forge:gunpowder", CommonTagNames.older("c:gunpowders", TagConvention.FORGE));
        assertEquals("forge:glass", CommonTagNames.older("c:glass_blocks", TagConvention.FORGE));
        assertEquals("c:diamonds", CommonTagNames.older("c:gems/diamond", TagConvention.FABRIC));
        assertEquals("c:redstone_dusts", CommonTagNames.older("c:dusts/redstone", TagConvention.FABRIC));
        // tags outside the table follow the loader's pattern
        assertEquals("forge:ingots/tin", CommonTagNames.older("c:ingots/tin", TagConvention.FORGE));
        assertEquals("c:tin_ingots", CommonTagNames.older("c:ingots/tin", TagConvention.FABRIC));
        assertEquals("c:tin_blocks", CommonTagNames.older("c:storage_blocks/tin", TagConvention.FABRIC));
        assertEquals("c:gems/ruby", CommonTagNames.older("c:gems/ruby", TagConvention.FABRIC));
        assertEquals("minecraft:planks", CommonTagNames.older("minecraft:planks", TagConvention.FORGE));
        // a tag that became vanilla takes the vanilla name, and is not defined again
        assertEquals("minecraft:music_discs", CommonTagNames.older("c:music_discs", TagConvention.FABRIC));
        assertFalse(CommonTagNames.definitions(TagConvention.FABRIC).containsKey("minecraft:music_discs"));
    }

    @ParameterizedTest
    @EnumSource(TagConvention.class)
    void theTagDefinitionsHoldOnlyVanillaEntries(TagConvention convention) {
        Map<String, JsonObject> files = DataDowngrade.commonTagFiles(convention);
        assertFalse(files.isEmpty());
        for (Map.Entry<String, JsonObject> file : files.entrySet()) {
            assertTrue(file.getKey().matches("data/[a-z]+/tags/items/[a-z_/]+\\.json"), file.getKey());
            assertFalse(file.getValue().get("replace").getAsBoolean());
            JsonArray values = file.getValue().getAsJsonArray("values");
            assertTrue(values.size() > 0, file.getKey());
            for (JsonElement value : values) {
                assertTrue(value.getAsString().startsWith("minecraft:") || value.getAsString().startsWith("#minecraft:"),
                        file.getKey() + ": " + value);
            }
        }
    }

    @Test
    void recipeResultsConditionsAndCookingResults() {
        JsonObject recipe = JsonParser.parseString("""
                {"neoforge:conditions": [{"type": "neoforge:not", "value": {"type": "neoforge:mod_loaded",
                  "modid": "x"}}], "type": "minecraft:crafting_shapeless", "ingredients": [{"tag": "c:strings"},
                  [{"item": "minecraft:stick"}, {"tag": "c:ingots/gold"}]], "result": {"id": "mcheli:fuel", "count": 2}}
                """).getAsJsonObject();
        JsonObject forge = DataDowngrade.olderJson("recipe/a.json", recipe, TagConvention.FORGE).getAsJsonObject();
        assertEquals(JsonParser.parseString("""
                {"conditions": [{"type": "forge:not", "value": {"type": "forge:mod_loaded", "modid": "x"}}],
                 "type": "minecraft:crafting_shapeless", "ingredients": [{"tag": "forge:string"},
                 [{"item": "minecraft:stick"}, {"tag": "forge:ingots/gold"}]], "result": {"item": "mcheli:fuel",
                 "count": 2}}
                """), forge);
        JsonObject fabric = DataDowngrade.olderJson("recipe/a.json", recipe, TagConvention.FABRIC).getAsJsonObject();
        // Fabric ignores NeoForge's conditions in both layouts
        assertEquals(recipe.get("neoforge:conditions"), fabric.get("neoforge:conditions"));
        assertEquals("c:gold_ingots",
                fabric.getAsJsonArray("ingredients").get(1).getAsJsonArray().get(1).getAsJsonObject().get("tag")
                        .getAsString());

        JsonObject smelting = JsonParser.parseString("""
                {"type": "minecraft:smelting", "ingredient": {"item": "minecraft:sand"},
                 "result": {"id": "minecraft:glass", "count": 1}}""").getAsJsonObject();
        assertEquals("minecraft:glass", DataDowngrade.olderJson("recipe/b.json", smelting, TagConvention.FORGE)
                .getAsJsonObject().get("result").getAsString());
    }

    @Test
    void tagFilesFoldersAndOtherFiles() {
        JsonObject tag = JsonParser.parseString("""
                {"values": ["minecraft:stick", "#c:ingots/iron", {"id": "#c:gunpowders", "required": false}]}
                """).getAsJsonObject();
        assertEquals(JsonParser.parseString("""
                {"values": ["minecraft:stick", "#forge:ingots/iron", {"id": "#forge:gunpowder", "required": false}]}
                """), DataDowngrade.olderJson("tags/item/x.json", tag, TagConvention.FORGE));

        assertEquals("recipes/a/b.json", DataDowngrade.olderPath("recipe/a/b.json"));
        assertEquals("tags/items/x.json", DataDowngrade.olderPath("tags/item/x.json"));
        assertEquals("tags/blocks/mineable/pickaxe.json", DataDowngrade.olderPath("tags/block/mineable/pickaxe.json"));
        assertEquals("tags/damage_type/x.json", DataDowngrade.olderPath("tags/damage_type/x.json"));
        assertEquals("structures/empty.nbt", DataDowngrade.olderPath("structure/empty.nbt"));
        for (String folder : NEWER_FOLDERS) {
            String path = folder + "/x.json";
            assertEquals(path, DataDowngrade.newerPath(DataDowngrade.olderPath(path)));
        }
        assertEquals("assets/mcheli/lang/en_us.json", DataDowngrade.olderResourcePath("assets/mcheli/lang/en_us.json"));
        JsonElement loot = JsonParser.parseString("{\"type\": \"minecraft:block\"}");
        assertSame(loot, DataDowngrade.olderResourceJson("data/mcheli/loot_table/x.json", loot, TagConvention.FORGE,
                OLDER_PACK_FORMAT));
    }

    /** The ids of the tags the rewritten data defines. */
    private static Set<String> definedTags(Map<String, JsonElement> data) {
        Set<String> tags = new HashSet<>();
        for (String path : data.keySet()) {
            int tagsAt = path.indexOf("/tags/items/");
            if (path.startsWith("data/") && tagsAt > 0) {
                tags.add(path.substring("data/".length(), tagsAt) + ":"
                        + path.substring(tagsAt + "/tags/items/".length(), path.length() - ".json".length()));
            }
        }
        return tags;
    }

    /** Every {@code "tag"} a recipe names. */
    private static List<String> tags(JsonElement element, List<String> out) {
        if (element.isJsonArray()) {
            element.getAsJsonArray().forEach(item -> tags(item, out));
        } else if (element.isJsonObject()) {
            for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
                if ("tag".equals(entry.getKey())) {
                    out.add(entry.getValue().getAsString());
                } else {
                    tags(entry.getValue(), out);
                }
            }
        }
        return out;
    }
}
