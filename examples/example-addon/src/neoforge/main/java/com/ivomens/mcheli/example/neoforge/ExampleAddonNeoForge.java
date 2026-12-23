package com.ivomens.mcheli.example.neoforge;

import com.ivomens.mcheli.example.ExampleAddon;
import com.ivomens.mcheli.example.ExampleConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * The NeoForge entry point (Minecraft 1.21.1): the server config built from {@link ExampleConfig} with NeoForge's
 * config spec, then {@link ExampleAddon#init()}. MCHeli is a required dependency (neoforge.mods.toml), so it is
 * loaded first.
 */
@Mod(ExampleAddon.MOD_ID)
public final class ExampleAddonNeoForge {

    public ExampleAddonNeoForge(ModContainer container) {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        ExampleConfig.ALL.forEach(setting -> define(builder, setting));
        container.registerConfig(ModConfig.Type.SERVER, builder.build());
        ExampleAddon.init();
    }

    private static <T> void define(ModConfigSpec.Builder builder, ExampleConfig.Setting<T> setting) {
        ModConfigSpec.ConfigValue<T> value = builder.comment(setting.comment())
                .define(setting.key(), setting.defaultValue());
        setting.bind(value::get, value::set);
    }
}
