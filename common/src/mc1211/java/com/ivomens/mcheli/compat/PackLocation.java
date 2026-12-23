package com.ivomens.mcheli.compat;

import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;

/**
 * Who a pack is: its id and title. 1.21.1 passes this around as a {@code PackLocationInfo} (with its source and its
 * known-pack info), which its packs return from {@code location()}; 1.20.1 knows a pack by its id string
 * ({@code packId()}). Made by {@link Packs#builtIn}. This is the 1.21.1 half: it holds the {@code PackLocationInfo}.
 */
public final class PackLocation {

    private final PackLocationInfo info;

    PackLocation(PackLocationInfo info) {
        this.info = info;
    }

    public String id() {
        return this.info.id();
    }

    public Component title() {
        return this.info.title();
    }

    PackLocationInfo info() {
        return this.info;
    }
}
