package com.ivomens.mcheli.compat;

import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import org.jetbrains.annotations.NotNull;

/**
 * A pack whose files the mod serves. 1.21.1's {@code PackResources} says who it is with {@code location()} (a
 * {@code PackLocationInfo}), 1.20.1's with {@code packId()}; subclasses are built with their {@link PackLocation} and
 * implement the rest of {@code PackResources}, which is the same on both. This is the 1.21.1 half.
 */
public abstract class VersionedPackResources implements PackResources {

    private final PackLocation location;

    protected VersionedPackResources(PackLocation location) {
        this.location = location;
    }

    public final PackLocation packLocation() {
        return this.location;
    }

    @Override
    public final @NotNull PackLocationInfo location() {
        return this.location.info();
    }
}
