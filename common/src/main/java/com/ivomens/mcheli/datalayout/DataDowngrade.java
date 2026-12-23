package com.ivomens.mcheli.datalayout;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * Rewrites data files written in the data pack layout of our resources (pack format 34 and later: singular folders,
 * recipe results as {@code {"id": ...}}, common tags as {@code c:<kind>/<material>}) to the layout of pack format 15
 * (plural folders, {@code {"item": ...}}, each loader's own common tags; see {@link CommonTagNames}). Our resources
 * are written once, in the newer layout; the build runs this over them for versions that read the older one, and
 * those versions run it at load time over the recipes the mod generates and the data of content packs. It knows
 * only JSON (Gson), so the build can run it too.
 * <ul>
 *     <li>Folders: {@code recipe}, {@code loot_table}, {@code advancement}, {@code function}, {@code predicate},
 *     {@code item_modifier}, {@code structure} and the tag folders of blocks, items, entity types, fluids and game
 *     events take their plural names.</li>
 *     <li>Recipes: the result's {@code id} becomes {@code item} (cooking recipes take the bare item id); common tags
 *     are renamed; on Forge, NeoForge's {@code neoforge:conditions} become Forge's {@code conditions} with
 *     {@code forge:} condition types (Fabric ignored them before as it does now).</li>
 *     <li>Tags: references to common tags in the values are renamed.</li>
 *     <li>{@code pack.mcmeta}: the pack format.</li>
 * </ul>
 */
public final class DataDowngrade {

    /** The pack format of our resources' layout; versions below it read the older layout. */
    public static final int NEWER_LAYOUT_PACK_FORMAT = 34;

    private static final Map<String, String> FOLDERS = Map.ofEntries(
            Map.entry("recipe", "recipes"), Map.entry("loot_table", "loot_tables"),
            Map.entry("advancement", "advancements"), Map.entry("function", "functions"),
            Map.entry("predicate", "predicates"), Map.entry("item_modifier", "item_modifiers"),
            Map.entry("structure", "structures"), Map.entry("tags/block", "tags/blocks"),
            Map.entry("tags/item", "tags/items"), Map.entry("tags/entity_type", "tags/entity_types"),
            Map.entry("tags/fluid", "tags/fluids"), Map.entry("tags/game_event", "tags/game_events"));
    private static final Set<String> COOKING = Set.of("minecraft:smelting", "minecraft:blasting", "minecraft:smoking",
            "minecraft:campfire_cooking");
    private static final String DATA = "data/";
    private static final String TAG = "tag";
    private static final String NEOFORGE = "neoforge:";

    private DataDowngrade() {
    }

    /** A path inside a namespace's data folder in the older layout: {@code recipe/a.json} to {@code recipes/a.json}. */
    public static String olderPath(String path) {
        for (Map.Entry<String, String> folder : FOLDERS.entrySet()) {
            if (path.startsWith(folder.getKey() + "/")) {
                return folder.getValue() + path.substring(folder.getKey().length());
            }
        }
        return path;
    }

    /** The reverse of {@link #olderPath}: where a file the older layout asks for lies in the newer one. */
    public static String newerPath(String path) {
        for (Map.Entry<String, String> folder : FOLDERS.entrySet()) {
            if (path.startsWith(folder.getValue() + "/")) {
                return folder.getKey() + path.substring(folder.getValue().length());
            }
        }
        return path;
    }

    /** A file of a pack ({@code data/mcheli/recipe/fuel.json}) in the older layout; others stay where they are. */
    public static String olderResourcePath(String resourcePath) {
        int namespaceEnd = resourcePath.startsWith(DATA) ? resourcePath.indexOf('/', DATA.length()) : -1;
        if (namespaceEnd < 0) {
            return resourcePath;
        }
        return resourcePath.substring(0, namespaceEnd + 1) + olderPath(resourcePath.substring(namespaceEnd + 1));
    }

    /**
     * A JSON file of a pack, by its path in the newer layout ({@code pack.mcmeta}, {@code data/<ns>/...}), rewritten
     * for the older layout. Returns {@code json} itself when nothing changes.
     */
    public static JsonElement olderResourceJson(String resourcePath, JsonElement json, TagConvention tags,
                                                int packFormat) {
        if ("pack.mcmeta".equals(resourcePath)) {
            return packMeta(json, packFormat);
        }
        int namespaceEnd = resourcePath.startsWith(DATA) ? resourcePath.indexOf('/', DATA.length()) : -1;
        return namespaceEnd < 0 ? json : olderJson(resourcePath.substring(namespaceEnd + 1), json, tags);
    }

    /**
     * A data file, by its path inside its namespace's data folder in the newer layout ({@code recipe/fuel.json}),
     * rewritten for the older layout. Returns {@code json} itself when nothing changes.
     */
    public static JsonElement olderJson(String path, JsonElement json, TagConvention tags) {
        if (!json.isJsonObject()) {
            return json;
        }
        if (path.startsWith("recipe/")) {
            return recipe(json.getAsJsonObject(), tags);
        }
        if (path.startsWith("tags/")) {
            return tag(json.getAsJsonObject(), tags);
        }
        return json;
    }

    private static JsonElement packMeta(JsonElement json, int packFormat) {
        if (!json.isJsonObject() || !json.getAsJsonObject().has("pack")) {
            return json;
        }
        JsonObject meta = json.getAsJsonObject().deepCopy();
        meta.getAsJsonObject("pack").addProperty("pack_format", packFormat);
        return meta;
    }

    private static JsonObject recipe(JsonObject recipe, TagConvention tags) {
        JsonObject out = new JsonObject();
        boolean cooking = recipe.has("type") && COOKING.contains(recipe.get("type").getAsString());
        for (Map.Entry<String, JsonElement> entry : recipe.entrySet()) {
            String key = entry.getKey();
            JsonElement value = entry.getValue();
            if ("result".equals(key) && value.isJsonObject()) {
                out.add(key, result(value.getAsJsonObject(), cooking));
            } else if ((NEOFORGE + "conditions").equals(key) && tags == TagConvention.FORGE) {
                out.add("conditions", forgeConditions(value));
            } else {
                out.add(key, ingredientTags(value, tags));
            }
        }
        return out;
    }

    /** {@code {"id": ..., "count": n}} as {@code {"item": ..., "count": n}}, or the bare id for cooking recipes. */
    private static JsonElement result(JsonObject result, boolean cooking) {
        if (!result.has("id")) {
            return result;
        }
        if (cooking) {
            return new JsonPrimitive(result.get("id").getAsString());
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : result.entrySet()) {
            out.add("id".equals(entry.getKey()) ? "item" : entry.getKey(), entry.getValue());
        }
        return out;
    }

    /** A copy of {@code element} with every {@code "tag"} string renamed. */
    private static JsonElement ingredientTags(JsonElement element, TagConvention tags) {
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement item : element.getAsJsonArray()) {
                out.add(ingredientTags(item, tags));
            }
            return out;
        }
        if (!element.isJsonObject()) {
            return element;
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            boolean tagName = TAG.equals(entry.getKey()) && value.isJsonPrimitive();
            out.add(entry.getKey(), tagName ? new JsonPrimitive(CommonTagNames.older(value.getAsString(), tags))
                    : ingredientTags(value, tags));
        }
        return out;
    }

    /** NeoForge's condition list as Forge's: the same conditions and fields, {@code forge:} types. */
    private static JsonElement forgeConditions(JsonElement element) {
        if (element.isJsonArray()) {
            JsonArray out = new JsonArray();
            for (JsonElement item : element.getAsJsonArray()) {
                out.add(forgeConditions(item));
            }
            return out;
        }
        if (!element.isJsonObject()) {
            return element;
        }
        JsonObject out = new JsonObject();
        for (Map.Entry<String, JsonElement> entry : element.getAsJsonObject().entrySet()) {
            JsonElement value = entry.getValue();
            if ("type".equals(entry.getKey()) && value.isJsonPrimitive() && value.getAsString().startsWith(NEOFORGE)) {
                out.addProperty("type", "forge:" + value.getAsString().substring(NEOFORGE.length()));
            } else {
                out.add(entry.getKey(), forgeConditions(value));
            }
        }
        return out;
    }

    /** A tag file with the common tags among its values renamed ({@code "#c:..."} or {@code {"id": "#c:..."}}). */
    private static JsonObject tag(JsonObject tag, TagConvention tags) {
        if (!tag.has("values") || !tag.get("values").isJsonArray()) {
            return tag;
        }
        JsonObject out = tag.deepCopy();
        JsonArray values = new JsonArray();
        for (JsonElement value : tag.getAsJsonArray("values")) {
            if (value.isJsonPrimitive()) {
                values.add(tagValue(value.getAsString(), tags));
            } else if (value.isJsonObject() && value.getAsJsonObject().has("id")) {
                JsonObject entry = value.getAsJsonObject().deepCopy();
                entry.addProperty("id", tagValue(entry.get("id").getAsString(), tags));
                values.add(entry);
            } else {
                values.add(value);
            }
        }
        out.add("values", values);
        return out;
    }

    private static String tagValue(String value, TagConvention tags) {
        return value.startsWith("#") ? "#" + CommonTagNames.older(value.substring(1), tags) : value;
    }

    /**
     * The tag files the older resources add so that every common tag the rewritten data may name exists
     * ({@link CommonTagNames#definitions}): pack path ({@code data/forge/tags/items/ingots/iron.json}) to JSON.
     */
    public static Map<String, JsonObject> commonTagFiles(TagConvention tags) {
        Map<String, JsonObject> files = new TreeMap<>();
        for (Map.Entry<String, List<String>> definition : CommonTagNames.definitions(tags).entrySet()) {
            String id = definition.getKey();
            int colon = id.indexOf(':');
            JsonObject json = new JsonObject();
            json.addProperty("replace", false);
            JsonArray values = new JsonArray();
            definition.getValue().forEach(values::add);
            json.add("values", values);
            files.put(DATA + id.substring(0, colon) + "/tags/items/" + id.substring(colon + 1) + ".json", json);
        }
        return files;
    }
}
