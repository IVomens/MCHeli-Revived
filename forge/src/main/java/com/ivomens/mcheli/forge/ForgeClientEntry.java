package com.ivomens.mcheli.forge;

import net.minecraftforge.eventbus.api.IEventBus;

/**
 * The client wiring, which the entry point starts on the physical client only. Forge 1.20.1's {@code @Mod} has no
 * client-only entry point (NeoForge 1.21.1 constructs {@code McheliNeoForgeClient} for that), and the entry point may
 * not name the client package, so it finds the client's implementation as a service.
 */
public interface ForgeClientEntry {

    /** Wires the client listeners to the mod bus and the game bus. */
    void register(IEventBus modBus);
}
