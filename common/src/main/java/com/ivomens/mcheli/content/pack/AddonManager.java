package com.ivomens.mcheli.content.pack;

import com.ivomens.mcheli.util.Ids;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.gson.JsonObject;
import com.ivomens.mcheli.compat.DataLayout;
import com.ivomens.mcheli.compat.PackLocation;
import com.ivomens.mcheli.compat.Packs;
import com.ivomens.mcheli.content.recipe.GeneratedRecipes;
import com.ivomens.mcheli.content.recipe.RecipeJson;
import com.ivomens.mcheli.platform.Services;
import com.ivomens.mcheli.util.ModLogger;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.RepositorySource;

import javax.annotation.Nullable;
import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

public class AddonManager {

    public static final Pattern ZIP_PATTERN = Pattern.compile("(.+)\\.(zip|jar)$");
    public static final String BUILTIN_ADDON_DOMAIN = "@builtin";
    public static final String ADDON_FOLDER_NAME = "mcheli_addons";
    private static final Map<String, AddonPack> ADDON_LIST = Maps.newLinkedHashMap();

    @Nullable
    public static AddonPack get(String addonDomain) {
        return BUILTIN_ADDON_DOMAIN.equals(addonDomain) ? BuiltinAddonPack.instance() : ADDON_LIST.get(addonDomain);
    }

    public static List<AddonPack> getLoadedAddons() {
        return ImmutableList.copyOf(ADDON_LIST.values());
    }

    /**
     * The {@code mcheli_addons} folder in the game directory.
     */
    public static File getAddonDir() {
        return Services.PLATFORM.getGameDir().resolve(ADDON_FOLDER_NAME).toFile();
    }

    public static List<AddonPack> loadAddons(File addonDir) {
        ModLogger.info("Loading content from: " + addonDir.getAbsolutePath());
        checkExistAddonDir(addonDir);
        List<AddonPack> addons = Lists.newArrayList();
        File[] addonFiles = addonDir.listFiles();
        if (addonFiles == null) {
            addonFiles = new File[0];
        }
        Arrays.sort(addonFiles, PackOrder.LOAD_ORDER);

        ModLogger.info("Found contents: " + Arrays.toString(addonFiles));
        for (File addonFile : PackOrder.withModPacks(addonFiles, ModContentPacks.extract(addonDir))) {
            if (validAddonPath(addonFile)) {
                AddonPack data = loadAddon(addonFile);
                if (data != null) {
                    addons.add(data);
                }
            }
        }

        checkExistAddonDir(GeneratedAddonPack.instance().getFile());
        ModLogger.info("Loaded {} addon packs", addons.size());
        return addons;
    }

    @Nullable
    private static AddonPack loadAddon(File addonFile) {
        try {
            AddonPack addonPack = AddonPack.create(addonFile);
            AddonPack sameDomain = ADDON_LIST.put(addonPack.getDomain(), addonPack);
            if (sameDomain != null && !sameDomain.getFile().equals(addonFile)) {
                ModLogger.warn("Addon packs '{}' and '{}' both use the domain '{}'; give each pack its own, or an "
                        + "in-game reload reads the wrong pack's files", sameDomain.getFile().getName(),
                        addonFile.getName(), addonPack.getDomain());
            }
            return addonPack;
        } catch (Exception e) {
            ModLogger.error("Failed to load addon pack '{}'", addonFile.getName(), e);
            return null;
        }
    }

    private static boolean validAddonPath(File addonFile) {
        return !GeneratedAddonPack.isGeneratedAddonName(addonFile) &&
                (addonFile.isDirectory() || ZIP_PATTERN.matcher(addonFile.getName()).matches());
    }

    private static void checkExistAddonDir(File addonDir) {
        if (!addonDir.exists()) {
            addonDir.mkdirs();
        }
    }

    // Resource / data packs

    /**
     * Adds one pack per loaded addon: client resources (textures, models, sounds, lang) and server data
     * (the addon's own data files plus its legacy recipes converted to 1.21 recipes). Also adds the
     * generated addon folder (client) and the generated recipe pack (server). The loader adds this source
     * to its client resource packs and to its server data packs.
     */
    public static RepositorySource packSource(PackType type) {
        return consumer -> {
            for (AddonPack addon : getLoadedAddons()) {
                Pack pack = createAddonPack(addon, type);
                if (pack != null) {
                    consumer.accept(pack);
                }
            }
            if (type == PackType.CLIENT_RESOURCES) {
                Pack generated = createAddonPack(GeneratedAddonPack.instance(), type);
                if (generated != null) {
                    consumer.accept(generated);
                }
            } else {
                consumer.accept(createGeneratedRecipePack());
            }
        };
    }

    @Nullable
    private static Pack createAddonPack(AddonPack addon, PackType type) {
        File file = addon.getFile();
        if (file == null || !file.exists()) {
            return null;
        }
        String id = "mcheli_addon/" + addon.getDomain() + (type == PackType.SERVER_DATA ? "/data" : "");
        PackLocation location = Packs.builtIn(id, Component.literal("MCHeli addon: " + addon.getName()));
        Packs.Opener files = Packs.files(file);
        Packs.Opener opener = type == PackType.SERVER_DATA
                ? AddonDataPackResources.opener(files, addon.getDomain())
                : files;
        return Packs.hidden(location, Component.literal(addon.getName()), type, Pack.Position.TOP, false, opener);
    }

    private static Pack createGeneratedRecipePack() {
        Component title = Component.literal("MCHeli generated recipes");
        PackLocation location = Packs.builtIn("mcheli_generated_recipes", title);
        return Packs.hidden(location, title, PackType.SERVER_DATA,
                Pack.Position.TOP, false, AddonManager::openGeneratedRecipes);
    }

    /** The generated recipes, written for the running version. */
    private static PackResources openGeneratedRecipes(PackLocation location) {
        Map<ResourceLocation, byte[]> files = new LinkedHashMap<>();
        for (Map.Entry<ResourceLocation, JsonObject> e : GeneratedRecipes.snapshot().entrySet()) {
            ResourceLocation id = e.getKey();
            String path = "recipe/" + id.getPath() + ".json";
            files.put(Ids.of(id.getNamespace(), DataLayout.dataPath(path)),
                    RecipeJson.toJsonString(DataLayout.dataJson(path, e.getValue())).getBytes(StandardCharsets.UTF_8));
        }
        return new MemoryPackResources(location, PackType.SERVER_DATA, files);
    }
}
