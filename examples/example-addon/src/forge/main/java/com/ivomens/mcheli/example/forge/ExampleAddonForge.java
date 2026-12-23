package com.ivomens.mcheli.example.forge;

import com.ivomens.mcheli.example.ExampleAddon;
import com.ivomens.mcheli.example.ExampleConfig;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLEnvironment;

/**
 * The Forge entry point (Minecraft 1.20.1; the same jar runs on NeoForge's 1.20.1 fork): the server config built
 * from {@link ExampleConfig} with Forge's config spec, then {@link ExampleAddon#init()}, and on a physical client
 * {@link ExampleAddonForgeClient}. MCHeli is a required dependency (mods.toml), so it is loaded first.
 */
@Mod(ExampleAddon.MOD_ID)
public final class ExampleAddonForge {

    public ExampleAddonForge() {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        ExampleConfig.ALL.forEach(setting -> define(builder, setting));
        ModLoadingContext.get().registerConfig(ModConfig.Type.SERVER, builder.build());
        ExampleAddon.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ExampleAddonForgeClient.register(FMLJavaModLoadingContext.get().getModEventBus());
        }
    }

    private static <T> void define(ForgeConfigSpec.Builder builder, ExampleConfig.Setting<T> setting) {
        ForgeConfigSpec.ConfigValue<T> value = builder.comment(setting.comment())
                .define(setting.key(), setting.defaultValue());
        setting.bind(value::get, value::set);
    }
}
