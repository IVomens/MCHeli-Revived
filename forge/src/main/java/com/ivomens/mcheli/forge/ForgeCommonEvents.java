package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.aircraft.AircraftEntity;
import com.ivomens.mcheli.content.def.vehicle.VehicleKinds;
import com.ivomens.mcheli.setup.CommonEventHooks;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.OnDatapackSyncEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.EntityLeaveLevelEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.level.LevelEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

/**
 * Game-bus listeners for both sides; each forwards to {@link CommonEventHooks}, at the same points and priorities
 * as the NeoForge module's. Forge 1.20.1 has one tick event per kind with a phase where NeoForge has Pre and Post
 * events. The incoming damage hook, which Forge has no event for (its attack event cannot change the amount), is a
 * mixin: {@code forge.mixin.LivingEntityMixin}.
 */
public final class ForgeCommonEvents {

    private ForgeCommonEvents() {
    }

    static void register(IEventBus bus) {
        bus.addListener((ServerStartingEvent e) -> CommonEventHooks.onServerStarting(e.getServer()));
        bus.addListener((ServerStartedEvent e) -> CommonEventHooks.onServerStarted(e.getServer()));
        bus.addListener((ServerStoppedEvent e) -> CommonEventHooks.onServerStopped(e.getServer()));
        bus.addListener(ForgeCommonEvents::onServerTick);
        bus.addListener(ForgeCommonEvents::onLevelTick);
        bus.addListener((LevelEvent.Unload e) -> CommonEventHooks.onLevelUnload(e.getLevel()));
        bus.addListener((RegisterCommandsEvent e) -> CommonEventHooks.registerCommands(e.getDispatcher(), e.getBuildContext()));
        bus.addListener(ForgeCommonEvents::onDatapackSync);

        bus.addListener(ForgeCommonEvents::onEntityJoinLevel);
        bus.addListener(EventPriority.LOWEST, ForgeCommonEvents::onEntityJoinedLevel);
        bus.addListener((EntityLeaveLevelEvent e) -> CommonEventHooks.onEntityLeaveLevel(e.getEntity(), e.getLevel()));
        bus.addListener(ForgeCommonEvents::onEntityInteract);
        bus.addListener(EventPriority.HIGHEST, ForgeCommonEvents::onAttackEntity);
        bus.addListener(EventPriority.HIGHEST, ForgeCommonEvents::onLeftClickBlock);
        bus.addListener(EventPriority.HIGHEST, ForgeCommonEvents::onPlayerTick);
        bus.addListener((LivingDeathEvent e) -> CommonEventHooks.onLivingDeath(e.getEntity()));
        bus.addListener(EventPriority.LOWEST, ForgeCommonEvents::onLivingDeathConfirmed);
        bus.addListener((PlayerEvent.Clone e) -> CommonEventHooks.onPlayerClone(e.getOriginal()));
        bus.addListener((PlayerEvent.PlayerRespawnEvent e) -> CommonEventHooks.onPlayerRespawn(e.getEntity()));
        bus.addListener((PlayerEvent.PlayerLoggedOutEvent e) -> CommonEventHooks.onPlayerLogout(e.getEntity()));
    }

    /** NeoForge's {@code ServerTickEvent.Post}. */
    private static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            CommonEventHooks.onServerTick(event.getServer());
        }
    }

    /** NeoForge's {@code LevelTickEvent.Pre} and {@code Post}, on both sides. */
    private static void onLevelTick(TickEvent.LevelTickEvent event) {
        Level level = event.level;
        if (event.phase == TickEvent.Phase.START) {
            CommonEventHooks.onLevelTickStart(level);
        } else {
            CommonEventHooks.onLevelTickEnd(level);
        }
    }

    /** NeoForge's {@code PlayerTickEvent.Pre}, on both sides. */
    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            CommonEventHooks.onPlayerTickStart(event.player);
        }
    }

    private static void onDatapackSync(OnDatapackSyncEvent event) {
        // A null player means a /reload for everyone; single-player joins need no re-resolve.
        if (event.getPlayer() == null) {
            CommonEventHooks.onDataPacksReloaded(event.getPlayerList().getServer());
        }
    }

    private static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        CommonEventHooks.onEntityJoinLevel(event.getEntity(), event.getLevel());
        // What the NeoForge module's aircraft listener does: aircraft carry their kind ("Plane", "Tank", ...) in
        // the loader's persistent data, as they always have.
        if (event.getEntity() instanceof AircraftEntity aircraft) {
            aircraft.getPersistentData().putString("EntityType", VehicleKinds.legacyEntityType(aircraft.kind()));
        }
    }

    private static void onEntityJoinedLevel(EntityJoinLevelEvent event) {
        if (!event.isCanceled()) {
            CommonEventHooks.onEntityJoinedLevel(event.getEntity(), event.getLevel());
        }
    }

    private static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        InteractionResult result = CommonEventHooks.onEntityInteract(event.getEntity(), event.getTarget(), event.getHand(),
                event.getItemStack());
        if (result != null) {
            event.setCanceled(true);
            event.setCancellationResult(result);
        }
    }

    private static void onAttackEntity(AttackEntityEvent event) {
        if (CommonEventHooks.shouldBlockMountedAttack(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onLeftClickBlock(PlayerInteractEvent.LeftClickBlock event) {
        if (CommonEventHooks.shouldBlockMountedAttack(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onLivingDeathConfirmed(LivingDeathEvent event) {
        CommonEventHooks.onLivingDeathConfirmed(event.getEntity());
    }
}
