package com.ivomens.mcheli.compat;

import com.ivomens.mcheli.platform.Services;
import net.minecraft.SharedConstants;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.FilePackResources;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackCompatibility;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.world.flag.FeatureFlagSet;
import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.util.List;
import java.util.Optional;

/**
 * Making the packs the mod adds (content packs, generated recipes, generated item models). 1.21.1 builds a
 * {@code Pack} from a {@code PackLocationInfo}, a resources supplier with {@code openPrimary}/{@code openFull}, a
 * {@code Pack.Metadata} and a {@code PackSelectionConfig}; 1.20.1 with {@code Pack.create} from an id, a title, a
 * supplier with {@code open(String)} and a {@code Pack.Info}. Here a pack is a {@link PackLocation} and an
 * {@link Opener}. This is the 1.21.1 half.
 */
public final class Packs {

    private Packs() {
    }

    /** Opens a pack's files. */
    @FunctionalInterface
    public interface Opener {

        PackResources open(PackLocation location);
    }

    /** The location of a pack the mod builds in. */
    public static PackLocation builtIn(String id, Component title) {
        return new PackLocation(new PackLocationInfo(id, title, PackSource.BUILT_IN, Optional.empty()));
    }

    /**
     * A pack that is always enabled (required), compatible with the running version, requests no feature flags and
     * has no overlays; the loader hides it from the pack selection screen and the saved pack list where it can.
     */
    public static Pack hidden(PackLocation location, Component description, PackType type, Pack.Position position,
                              boolean fixedPosition, Opener opener) {
        Pack.Metadata metadata = Services.PACKS.hidden(
                new Pack.Metadata(description, PackCompatibility.COMPATIBLE, FeatureFlagSet.of(), List.of()));
        return new Pack(location.info(), new Supplier(location, opener), metadata,
                new PackSelectionConfig(true, position, fixedPosition));
    }

    /** The files of a folder, or of a zip or jar file, as a pack. */
    public static Opener files(File file) {
        Pack.ResourcesSupplier supplier = file.isDirectory()
                ? new PathPackResources.PathResourcesSupplier(file.toPath())
                : new FilePackResources.FileResourcesSupplier(file);
        return location -> supplier.openPrimary(location.info());
    }

    /** The {@code pack.mcmeta} section of a generated pack of the running version. */
    public static PackMetadataSection metadataSection(Component description, PackType type) {
        return new PackMetadataSection(description, SharedConstants.getCurrentVersion().getPackVersion(type),
                Optional.empty());
    }

    /** Opens the pack's files for the primary and the full view alike (the mod's packs have no overlays). */
    private record Supplier(PackLocation location, Opener opener) implements Pack.ResourcesSupplier {

        @Override
        public @NotNull PackResources openPrimary(@NotNull PackLocationInfo info) {
            return this.opener.open(this.location);
        }

        @Override
        public @NotNull PackResources openFull(@NotNull PackLocationInfo info, Pack.@NotNull Metadata metadata) {
            return this.opener.open(this.location);
        }
    }
}
