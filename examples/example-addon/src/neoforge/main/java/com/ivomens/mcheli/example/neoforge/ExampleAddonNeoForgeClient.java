package com.ivomens.mcheli.example.neoforge;

import com.ivomens.mcheli.example.ExampleAddon;
import com.ivomens.mcheli.example.ExampleAddonClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/** The NeoForge client entry point, constructed only on a physical client: {@link ExampleAddonClient} at set-up. */
@Mod(value = ExampleAddon.MOD_ID, dist = Dist.CLIENT)
public final class ExampleAddonNeoForgeClient {

    public ExampleAddonNeoForgeClient(IEventBus modBus) {
        modBus.addListener(FMLClientSetupEvent.class, event -> ExampleAddonClient.setup());
    }
}
