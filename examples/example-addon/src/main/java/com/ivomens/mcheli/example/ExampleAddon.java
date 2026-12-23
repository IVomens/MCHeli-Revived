package com.ivomens.mcheli.example;

import com.ivomens.mcheli.api.McheliApi;
import com.ivomens.mcheli.api.event.WeaponFired;
import net.minecraft.ResourceLocationException;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.atomic.AtomicLong;

/**
 * An addon built against the MCHeli: Revived API alone. It ships a content pack ({@link ExamplePacks}),
 * counts every shot fired on the server, and stops shots fired by players inside the server's spawn
 * protection when the server config says so ({@link ExampleConfig}). It also turns tagged armor stands into
 * radar targets ({@link ExampleTargets}), orders wingmen through the API ({@link ExampleWingmen}) and keeps a
 * sortie count on every vehicle with the API's vehicle data ({@link ExampleSorties}).
 * <p>
 * This code is the same on every Minecraft version and loader; only the small entry points of each loader
 * ({@code src/neoforge} for NeoForge 1.21.1, {@code src/forge} for Forge and NeoForge 1.20.1) differ, and they call
 * {@link #init()} and build the config from {@link ExampleConfig}.
 */
public final class ExampleAddon {

    public static final String MOD_ID = "mcheli_example";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    /** Logs the running total every this many shots. */
    private static final long LOG_EVERY = 100;
    /** The shots fired since the game started; cancelled ones do not count. */
    private static final AtomicLong SHOTS = new AtomicLong();

    private ExampleAddon() {
    }

    /** Called once by the loader's entry point, while the mod is constructed. MCHeli is loaded by then. */
    public static void init() {
        McheliApi api = McheliApi.get();
        LOGGER.info("MCHeli API {} found", api.apiVersion());
        api.events().register(WeaponFired.class, ExampleAddon::onWeaponFired);
        ExampleAirspace.register(api.events());
        ExampleTargets.register(api.targets());
        ExampleSorties.register(api);
    }

    /**
     * {@code mcheli_example:<path>}. Built with {@code ResourceLocation.tryBuild}, which every Minecraft version
     * MCHeli supports has ({@code fromNamespaceAndPath} is 1.21 only).
     */
    public static ResourceLocation id(String path) {
        ResourceLocation id = ResourceLocation.tryBuild(MOD_ID, path);
        if (id == null) {
            throw new ResourceLocationException("Non [a-z0-9/._-] character in path of location: " + MOD_ID + ":"
                    + path);
        }
        return id;
    }

    /** The shots fired since the game started that were not cancelled. */
    public static long shotsFired() {
        return SHOTS.get();
    }

    /** Server thread, once per shot, before the shot is made. */
    private static void onWeaponFired(WeaponFired fired) {
        if (ExampleConfig.BLOCK_FIRE_IN_SPAWN_PROTECTION.get() && fired.shooter() instanceof ServerPlayer player
                && fired.level().getServer().isUnderSpawnProtection(fired.level(),
                BlockPos.containing(fired.origin()), player)) {
            fired.setCancelled(true);
            return;
        }
        long total = SHOTS.incrementAndGet();
        if (total % LOG_EVERY == 0) {
            LOGGER.info("{} MCHeli shots fired so far; the last one by {} with {}", total,
                    fired.shooter() != null ? fired.shooter().getName().getString() : "nobody", fired.weaponId());
        }
    }
}
