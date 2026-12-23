package com.ivomens.mcheli.content.pack;

import com.google.gson.JsonParser;
import com.ivomens.mcheli.compat.DataLayout;
import com.ivomens.mcheli.compat.PackLocation;
import com.ivomens.mcheli.compat.Packs;
import com.ivomens.mcheli.compat.VersionedPackResources;
import com.ivomens.mcheli.content.recipe.LegacyItemIds;
import com.ivomens.mcheli.content.recipe.LegacyRecipePacks;
import com.ivomens.mcheli.content.recipe.RecipeJson;
import com.ivomens.mcheli.util.Ids;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.resources.IoSupplier;

import javax.annotation.Nullable;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Server data view of an addon pack: the addon's own {@code data/} folder plus its legacy 1.12 recipes
 * ({@code assets/<ns>/recipes/*.json}) converted to {@code data/<ns>/recipe/*.json}. A recipe file the
 * addon ships in the 1.21 location takes precedence over the converted legacy one.
 * <p>
 * Addons write their data in 1.21's layout. Where the running version reads another one
 * ({@code compat.DataLayout}), a file it asks for that the addon does not have where asked is looked up where 1.21
 * keeps it and served rewritten for the running version (folders, recipe results, common tags).
 */
public class AddonDataPackResources extends VersionedPackResources {

    private final PackResources base;
    private final String sourceName;
    private Map<ResourceLocation, byte[]> converted;

    public AddonDataPackResources(PackLocation location, PackResources base, String sourceName) {
        super(location);
        this.base = base;
        this.sourceName = sourceName;
    }

    /** The addon's data, with its legacy recipes converted: opens {@code files} and wraps them. */
    public static Packs.Opener opener(Packs.Opener files, String sourceName) {
        return location -> new AddonDataPackResources(location, files.open(location), sourceName);
    }

    private Map<ResourceLocation, byte[]> converted() {
        if (this.converted == null) {
            this.converted = LegacyRecipePacks.convert(this.base, this.sourceName, LegacyItemIds::isRegistered);
        }
        return this.converted;
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getRootResource(String... elements) {
        return this.base.getRootResource(elements);
    }

    @Nullable
    @Override
    public IoSupplier<InputStream> getResource(PackType packType, ResourceLocation location) {
        if (packType != PackType.SERVER_DATA) {
            return null;
        }
        IoSupplier<InputStream> own = this.base.getResource(packType, location);
        if (own != null) {
            return own;
        }
        IoSupplier<InputStream> authored = this.authored(location);
        if (authored != null) {
            return authored;
        }
        byte[] data = this.converted().get(location);
        return data == null ? null : () -> new ByteArrayInputStream(data);
    }

    /** A file the addon wrote in 1.21's layout, rewritten for the running version; null where that is the same. */
    @Nullable
    private IoSupplier<InputStream> authored(ResourceLocation location) {
        String path = DataLayout.authoredPath(location.getPath());
        if (path.equals(location.getPath())) {
            return null;
        }
        IoSupplier<InputStream> file = this.base.getResource(PackType.SERVER_DATA,
                Ids.of(location.getNamespace(), path));
        return file == null ? null : rewritten(path, file);
    }

    private IoSupplier<InputStream> rewritten(String path, IoSupplier<InputStream> file) {
        if (!path.endsWith(".json")) {
            return file;
        }
        return () -> {
            try (Reader reader = new InputStreamReader(file.get(), StandardCharsets.UTF_8)) {
                String json = RecipeJson.toJsonString(DataLayout.dataJson(path, JsonParser.parseReader(reader)));
                return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
            } catch (RuntimeException e) {
                throw new IOException("Could not read " + path + " of pack " + this.sourceName, e);
            }
        };
    }

    @Override
    public void listResources(PackType packType, String namespace, String path, ResourceOutput resourceOutput) {
        if (packType != PackType.SERVER_DATA) {
            return;
        }
        Set<ResourceLocation> seen = new HashSet<>();
        this.base.listResources(packType, namespace, path, (rl, sup) -> {
            seen.add(rl);
            resourceOutput.accept(rl, sup);
        });
        String authored = DataLayout.authoredPath(path);
        if (!authored.equals(path)) {
            this.base.listResources(packType, namespace, authored, (rl, sup) -> {
                ResourceLocation asked = Ids.of(namespace, DataLayout.dataPath(rl.getPath()));
                if (seen.add(asked)) {
                    resourceOutput.accept(asked, rewritten(rl.getPath(), sup));
                }
            });
        }
        String prefix = path.endsWith("/") ? path : path + "/";
        for (Map.Entry<ResourceLocation, byte[]> e : this.converted().entrySet()) {
            ResourceLocation rl = e.getKey();
            if (rl.getNamespace().equals(namespace) && rl.getPath().startsWith(prefix) && !seen.contains(rl)) {
                byte[] data = e.getValue();
                resourceOutput.accept(rl, () -> new ByteArrayInputStream(data));
            }
        }
    }

    @Override
    public Set<String> getNamespaces(PackType packType) {
        if (packType != PackType.SERVER_DATA) {
            return Set.of();
        }
        Set<String> set = new HashSet<>(this.base.getNamespaces(PackType.SERVER_DATA));
        for (ResourceLocation rl : this.converted().keySet()) {
            set.add(rl.getNamespace());
        }
        return set;
    }

    @Nullable
    @Override
    public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) throws IOException {
        try {
            return this.base.getMetadataSection(deserializer);
        } catch (Exception e) {
            // legacy pack.mcmeta files are not always valid for 1.21; the pack metadata is supplied separately
            return null;
        }
    }

    @Override
    public void close() {
        this.base.close();
    }
}
