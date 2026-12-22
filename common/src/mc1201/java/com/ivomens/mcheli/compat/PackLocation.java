package com.ivomens.mcheli.compat;

import net.minecraft.network.chat.Component;

/**
 * Who a pack is: its id and title. 1.21.1 passes this around as a {@code PackLocationInfo} (with its source and its
 * known-pack info), which its packs return from {@code location()}; 1.20.1 knows a pack by its id string
 * ({@code packId()}). Made by {@link Packs#builtIn}. This is the 1.20.1 half: the id and the title.
 */
public final class PackLocation {

    private final String id;
    private final Component title;

    PackLocation(String id, Component title) {
        this.id = id;
        this.title = title;
    }

    public String id() {
        return this.id;
    }

    public Component title() {
        return this.title;
    }
}
