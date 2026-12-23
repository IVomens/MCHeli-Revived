package com.ivomens.mcheli.example;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The addon's server config: {@code serverconfig/mcheli_example-server.toml} in each world. The settings are
 * declared here, once; the loader's entry point builds its config spec from {@link #ALL} (NeoForge's
 * {@code ModConfigSpec}, Forge's {@code ForgeConfigSpec}) and {@linkplain Setting#bind binds} each setting to its
 * value there, so the rest of the addon reads and writes them the same way on every loader.
 */
public final class ExampleConfig {

    /** Whether shots by players inside the server's spawn protection are stopped. */
    public static final Setting<Boolean> BLOCK_FIRE_IN_SPAWN_PROTECTION = new Setting<>(
            "blockFireInSpawnProtection", true,
            "Stop MCHeli weapons fired by players inside the server's spawn protection.");
    /** Whether players inside the server's spawn protection may not fly or place aircraft. */
    public static final Setting<Boolean> NO_FLY_ZONE_AT_SPAWN = new Setting<>(
            "noFlyZoneAtSpawn", true,
            "Players inside the server's spawn protection may not take the pilot's seat of a",
            "helicopter or plane, or place one.");
    /** The namespace of a mod whose damage types vehicles take half damage from; empty for none. */
    public static final Setting<String> HALF_DAMAGE_FROM_MOD = new Setting<>(
            "halfDamageFromMod", "",
            "MCHeli vehicles take half damage from the damage types of this mod (its namespace,",
            "such as \"othergunmod\"). Empty for none.");
    /** Every setting, in the order of the config file. */
    public static final List<Setting<?>> ALL = List.of(BLOCK_FIRE_IN_SPAWN_PROTECTION, NO_FLY_ZONE_AT_SPAWN,
            HALF_DAMAGE_FROM_MOD);

    private ExampleConfig() {
    }

    /**
     * One setting: its key, default and comment, and once the loader's config spec is built, the value there.
     * Until then it reads as its default.
     */
    public static final class Setting<T> {

        private final String key;
        private final T defaultValue;
        private final String[] comment;
        private volatile Supplier<T> getter;
        private volatile Consumer<T> setter;

        private Setting(String key, T defaultValue, String... comment) {
            this.key = key;
            this.defaultValue = defaultValue;
            this.comment = comment;
            this.getter = () -> defaultValue;
            this.setter = value -> {
                throw new IllegalStateException(key + " is not bound to a config value yet");
            };
        }

        public String key() {
            return this.key;
        }

        public T defaultValue() {
            return this.defaultValue;
        }

        public String[] comment() {
            return this.comment.clone();
        }

        /** Called by the loader's entry point with the value its config spec made for this setting. */
        public void bind(Supplier<T> getter, Consumer<T> setter) {
            this.getter = getter;
            this.setter = setter;
        }

        public T get() {
            return this.getter.get();
        }

        /** Changes the value in the loaded config (game tests). */
        public void set(T value) {
            this.setter.accept(value);
        }
    }
}
