package com.ivomens.mcheli.example.forge;

import com.ivomens.mcheli.example.ExampleAddonClient;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

/** The Forge client half, used only on a physical client: {@link ExampleAddonClient} at client set-up. */
final class ExampleAddonForgeClient {

    private ExampleAddonForgeClient() {
    }

    static void register(IEventBus modBus) {
        modBus.addListener((FMLClientSetupEvent event) -> ExampleAddonClient.setup());
    }
}
