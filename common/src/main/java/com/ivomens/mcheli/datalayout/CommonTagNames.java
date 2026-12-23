package com.ivomens.mcheli.datalayout;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/**
 * The common tags of the newer data layout ({@code c:ingots/iron}) under their older names ({@code forge:ingots/iron}
 * on Forge, {@code c:iron_ingots} on Fabric; see {@link TagConvention}), and the vanilla members each holds.
 * <p>
 * The tags listed here are the ones the mod's recipes, recipe strings and converted 1.12 ore names use. Each is
 * renamed by the table, every other {@code c:} tag by the loader's pattern: {@code forge:} plus the same path on
 * Forge; {@code c:<material>_<kind>} on Fabric for the kinds that have that form ({@code ingots}, {@code nuggets},
 * {@code dusts}, {@code ores}, {@code storage_blocks}, {@code rods}, {@code dyes}), else unchanged. A listed tag that
 * the loader has no name for keeps its newer name, and one that became a vanilla tag ({@code c:music_discs})
 * takes the vanilla name.
 * <p>
 * Not every loader defines every one of these tags in the older versions (Fabric API has no gunpowder tag, Forge no
 * crafting table tag), and a recipe naming a tag nobody defines cannot be crafted. So the older resources define
 * every listed tag themselves, under its older name, with the vanilla items the newer tag holds
 * ({@link #definitions}); tags merge, so where the loader defines the tag too, nothing changes.
 */
public final class CommonTagNames {

    private static final String COMMON = "c:";
    private static final String FORGE = "forge:";
    private static final String VANILLA = "minecraft:";
    private static final String[] DYE_COLORS = {
            "white", "orange", "magenta", "light_blue", "yellow", "lime", "pink", "gray", "light_gray", "cyan",
            "purple", "blue", "brown", "green", "red", "black"
    };

    /** Newer tag id to its older names and members. */
    private static final Map<String, Names> KNOWN = table();

    private CommonTagNames() {
    }

    /**
     * @param forge   the older name on Forge
     * @param fabric  the older name on Fabric
     * @param members the vanilla items (and vanilla {@code #tags}) the tag holds
     */
    private record Names(String forge, String fabric, List<String> members) {
    }

    /**
     * The older name of a tag ({@code c:ingots/iron} to {@code forge:ingots/iron}); tags outside {@code c:} are
     * returned unchanged.
     */
    public static String older(String tag, TagConvention convention) {
        if (!tag.startsWith(COMMON)) {
            return tag;
        }
        Names names = KNOWN.get(tag);
        if (names != null) {
            return convention == TagConvention.FORGE ? names.forge() : names.fabric();
        }
        String path = tag.substring(COMMON.length());
        return convention == TagConvention.FORGE ? FORGE + path : fabricPattern(path);
    }

    /**
     * The definitions the older resources carry, by older tag id: every listed tag whose older name is not a
     * vanilla tag, with the vanilla items (and vanilla tags) its newer counterpart holds. Sorted by id.
     */
    public static Map<String, List<String>> definitions(TagConvention convention) {
        Map<String, List<String>> definitions = new TreeMap<>();
        for (Names names : KNOWN.values()) {
            String id = convention == TagConvention.FORGE ? names.forge() : names.fabric();
            if (!id.startsWith(VANILLA)) {
                definitions.put(id, names.members());
            }
        }
        return Collections.unmodifiableMap(definitions);
    }

    /** Fabric's {@code c:<material>_<kind>} for the kinds that have that form. */
    private static String fabricPattern(String path) {
        int slash = path.indexOf('/');
        if (slash < 0 || path.indexOf('/', slash + 1) >= 0) {
            return COMMON + path;
        }
        String suffix = switch (path.substring(0, slash)) {
            case "ingots" -> "_ingots";
            case "nuggets" -> "_nuggets";
            case "dusts" -> "_dusts";
            case "ores" -> "_ores";
            case "storage_blocks" -> "_blocks";
            case "rods" -> "_rods";
            case "dyes" -> "_dyes";
            default -> null;
        };
        return suffix == null ? COMMON + path : COMMON + path.substring(slash + 1) + suffix;
    }

    private static Map<String, Names> table() {
        Map<String, Names> table = new LinkedHashMap<>();
        // the pattern names on both loaders
        for (String material : new String[]{"iron", "gold", "copper", "netherite"}) {
            pattern(table, "ingots/" + material, VANILLA + material + "_ingot");
        }
        pattern(table, "nuggets/iron", "minecraft:iron_nugget");
        pattern(table, "nuggets/gold", "minecraft:gold_nugget");
        pattern(table, "dusts/redstone", "minecraft:redstone");
        pattern(table, "dusts/glowstone", "minecraft:glowstone_dust");
        for (String material : new String[]{"iron", "gold", "diamond", "emerald", "redstone", "coal", "copper",
                "netherite", "raw_iron", "raw_gold", "raw_copper"}) {
            pattern(table, "storage_blocks/" + material, VANILLA + material + "_block");
        }
        pattern(table, "storage_blocks/lapis", "minecraft:lapis_block");
        pattern(table, "rods/wooden", "minecraft:stick");
        pattern(table, "rods/blaze", "minecraft:blaze_rod");
        for (String material : new String[]{"coal", "copper", "diamond", "emerald", "gold", "iron", "lapis",
                "redstone"}) {
            pattern(table, "ores/" + material, "#minecraft:" + material + "_ores");
        }
        pattern(table, "ores/netherite_scrap", "minecraft:ancient_debris");
        pattern(table, "ores/quartz", "minecraft:nether_quartz_ore");
        for (String color : DYE_COLORS) {
            put(table, "dyes/" + color, FORGE + "dyes/" + color, COMMON + color + "_dyes", VANILLA + color + "_dye");
        }
        gems(table);
        crops(table);
        blocks(table);
        materials(table);
        return Collections.unmodifiableMap(table);
    }

    private static void gems(Map<String, Names> table) {
        put(table, "gems/diamond", "forge:gems/diamond", "c:diamonds", "minecraft:diamond");
        put(table, "gems/emerald", "forge:gems/emerald", "c:emeralds", "minecraft:emerald");
        put(table, "gems/lapis", "forge:gems/lapis", "c:lapis", "minecraft:lapis_lazuli");
        put(table, "gems/quartz", "forge:gems/quartz", "c:quartz", "minecraft:quartz");
        put(table, "gems/amethyst", "forge:gems/amethyst", "c:gems/amethyst", "minecraft:amethyst_shard");
        put(table, "gems/prismarine", "forge:gems/prismarine", "c:gems/prismarine", "minecraft:prismarine_crystals");
        for (String material : new String[]{"iron", "gold", "copper"}) {
            put(table, "raw_materials/" + material, FORGE + "raw_materials/" + material,
                    COMMON + "raw_" + material + "_ores", VANILLA + "raw_" + material);
        }
    }

    private static void crops(Map<String, Names> table) {
        for (String crop : new String[]{"wheat", "potato", "carrot", "beetroot"}) {
            put(table, "crops/" + crop, FORGE + "crops/" + crop, COMMON + "crops/" + crop, VANILLA + crop);
        }
        put(table, "crops/sugar_cane", "c:crops/sugar_cane", "c:crops/sugar_cane", "minecraft:sugar_cane");
    }

    private static void blocks(Map<String, Names> table) {
        put(table, "glass_blocks", "forge:glass", "c:glass_blocks", stained("glass", "minecraft:glass",
                "minecraft:tinted_glass"));
        put(table, "glass_blocks/colorless", "forge:glass/colorless", "c:glass_blocks/colorless", "minecraft:glass");
        put(table, "glass_panes", "forge:glass_panes", "c:glass_panes", stained("glass_pane",
                "minecraft:glass_pane"));
        put(table, "glass_panes/colorless", "forge:glass_panes/colorless", "c:glass_panes/colorless",
                "minecraft:glass_pane");
        put(table, "chests", "forge:chests", "c:chests", "minecraft:chest", "minecraft:ender_chest",
                "minecraft:trapped_chest");
        put(table, "chests/wooden", "forge:chests/wooden", "c:chests/wooden", "minecraft:chest",
                "minecraft:trapped_chest");
        put(table, "chests/ender", "forge:chests/ender", "c:chests/ender", "minecraft:ender_chest");
        put(table, "chests/trapped", "forge:chests/trapped", "c:chests/trapped", "minecraft:trapped_chest");
        put(table, "fences/wooden", "forge:fences/wooden", "minecraft:wooden_fences", "#minecraft:wooden_fences");
        put(table, "fence_gates/wooden", "forge:fence_gates/wooden", "c:fence_gates/wooden", "minecraft:oak_fence_gate",
                "minecraft:spruce_fence_gate", "minecraft:birch_fence_gate", "minecraft:jungle_fence_gate",
                "minecraft:acacia_fence_gate", "minecraft:dark_oak_fence_gate", "minecraft:crimson_fence_gate",
                "minecraft:warped_fence_gate", "minecraft:mangrove_fence_gate", "minecraft:bamboo_fence_gate",
                "minecraft:cherry_fence_gate");
        put(table, "player_workstations/crafting_tables", "c:player_workstations/crafting_tables",
                "c:player_workstations/crafting_tables", "minecraft:crafting_table");
        put(table, "stones", "forge:stone", "c:stones", "minecraft:andesite", "minecraft:diorite", "minecraft:granite",
                "minecraft:stone", "minecraft:deepslate", "minecraft:tuff");
        put(table, "cobblestones", "forge:cobblestone", "c:cobblestones", "minecraft:cobblestone",
                "minecraft:infested_cobblestone", "minecraft:mossy_cobblestone", "minecraft:cobbled_deepslate");
        put(table, "sands", "forge:sand", "c:sands", "minecraft:sand", "minecraft:red_sand");
        put(table, "sandstone/blocks", "forge:sandstone", "c:sandstone_blocks", "minecraft:sandstone",
                "minecraft:cut_sandstone", "minecraft:chiseled_sandstone", "minecraft:smooth_sandstone",
                "minecraft:red_sandstone", "minecraft:cut_red_sandstone", "minecraft:chiseled_red_sandstone",
                "minecraft:smooth_red_sandstone");
        put(table, "gravels", "forge:gravel", "c:gravels", "minecraft:gravel");
        put(table, "netherracks", "forge:netherrack", "c:netherracks", "minecraft:netherrack");
        put(table, "obsidians", "forge:obsidian", "c:obsidians", "minecraft:obsidian", "minecraft:crying_obsidian");
    }

    private static void materials(Map<String, Names> table) {
        put(table, "strings", "forge:string", "c:strings", "minecraft:string");
        put(table, "gunpowders", "forge:gunpowder", "c:gunpowders", "minecraft:gunpowder");
        put(table, "eggs", "forge:eggs", "c:eggs", "minecraft:egg");
        put(table, "leathers", "forge:leather", "c:leathers", "minecraft:leather");
        put(table, "feathers", "forge:feathers", "c:feathers", "minecraft:feather");
        put(table, "bones", "forge:bones", "c:bones", "minecraft:bone");
        put(table, "slime_balls", "forge:slimeballs", "c:slime_balls", "minecraft:slime_ball");
        put(table, "ender_pearls", "forge:ender_pearls", "c:ender_pearls", "minecraft:ender_pearl");
        put(table, "nether_stars", "forge:nether_stars", "c:nether_stars", "minecraft:nether_star");
        put(table, "music_discs", "minecraft:music_discs", "minecraft:music_discs");
    }

    /** {@code first}, then the block in every stained colour. */
    private static String[] stained(String block, String... first) {
        String[] items = new String[first.length + DYE_COLORS.length];
        System.arraycopy(first, 0, items, 0, first.length);
        for (int i = 0; i < DYE_COLORS.length; i++) {
            items[first.length + i] = VANILLA + DYE_COLORS[i] + "_stained_" + block;
        }
        return items;
    }

    /** A tag named by the loaders' patterns. */
    private static void pattern(Map<String, Names> table, String path, String... members) {
        put(table, path, FORGE + path, fabricPattern(path), members);
    }

    private static void put(Map<String, Names> table, String path, String forge, String fabric, String... members) {
        table.put(COMMON + path, new Names(forge, fabric, List.of(members)));
    }
}
