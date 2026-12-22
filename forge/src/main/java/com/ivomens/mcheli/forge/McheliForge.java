package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.McheliMod;
import com.ivomens.mcheli.content.pack.AddonManager;
import com.ivomens.mcheli.setup.McheliCreativeTabs;
import com.ivomens.mcheli.util.Ids;
import com.ivomens.mcheli.wingman.McHeliWingman;
import com.ivomens.mcheli.world.WorldEntityTypes;
import com.ivomens.mcheli.world.gunner.GunnerEntity;
import net.minecraft.core.registries.Registries;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;

import java.util.ServiceLoader;

/**
 * Forge 1.20.1 entry point (also NeoForge's 1.20.1 fork): runs the common init and wires the mod bus and game bus to
 * the common hooks, as {@code McheliNeoForge} does. Payloads are registered by the common init itself (Forge makes a
 * channel at once, with no registration event), and chunk tickets are checked by one callback for the whole mod.
 */
@Mod(Ids.MOD_ID)
public final class McheliForge {

    public McheliForge() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ForgeRegistryHelper.attach(modBus);
        McheliMod.init();
        ForgeFluids.init();
        ForgeChunkTickets.registerValidationCallback();

        modBus.addListener(McheliForge::onRegister);
        modBus.addListener(McheliForge::onEntityAttributes);
        modBus.addListener(McheliForge::onLoadComplete);
        modBus.addListener(McheliForge::onBuildCreativeTabs);
        modBus.addListener((AddPackFindersEvent e) -> e.addRepositorySource(AddonManager.packSource(e.getPackType())));

        ForgeCapabilityProviders.register(MinecraftForge.EVENT_BUS);
        ForgeCommonEvents.register(MinecraftForge.EVENT_BUS);
        ForgePermissions.register(MinecraftForge.EVENT_BUS);

        if (FMLEnvironment.dist.isClient()) {
            ServiceLoader.load(ForgeClientEntry.class, McheliForge.class.getClassLoader()).findFirst()
                    .orElseThrow(() -> new IllegalStateException("The client wiring is missing"))
                    .register(modBus);
        }
    }

    private static void onRegister(RegisterEvent event) {
        if (event.getRegistryKey().equals(Registries.BLOCK)) {
            McheliMod.registerBlocks();
        } else if (event.getRegistryKey().equals(Registries.ITEM)) {
            McheliMod.registerItems();
        }
    }

    private static void onEntityAttributes(EntityAttributeCreationEvent event) {
        event.put(WorldEntityTypes.GUNNER.get(), GunnerEntity.createAttributes().build());
    }

    private static void onLoadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(McheliMod::onLoadComplete);
    }

    private static void onBuildCreativeTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == McheliCreativeTabs.ITEMS.getTab()) {
            McHeliWingman.CREATIVE_TAB_ITEMS.forEach(i -> event.accept(i.get()));
            event.accept(ForgeFluids.MCH_FUEL_BUCKET.get());
        }
    }
}
