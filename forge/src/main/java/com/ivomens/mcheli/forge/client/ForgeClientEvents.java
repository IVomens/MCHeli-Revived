package com.ivomens.mcheli.forge.client;

import com.ivomens.mcheli.client.camera.CameraAngles;
import com.ivomens.mcheli.setup.client.ClientEventHooks;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.client.event.RenderNameTagEvent;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.Set;

/**
 * Client game-bus listeners, each forwarding to {@link ClientEventHooks}, as {@code NeoForgeClientEvents}. Forge
 * 1.20.1's tick events carry a phase where NeoForge has Pre and Post events. The detached camera distance and the
 * player turn, which Forge 1.20.1 has no events for, are client mixins ({@code forge.mixin.client}).
 */
final class ForgeClientEvents {

    /**
     * Vanilla HUD overlays hidden while riding (the hotbar stays visible). NeoForge's {@code CAMERA_OVERLAYS} layer
     * is five overlays on Forge 1.20.1.
     */
    private static final Set<ResourceLocation> HIDDEN_OVERLAYS = Set.of(
            VanillaGuiOverlay.BOSS_EVENT_PROGRESS.id(),
            VanillaGuiOverlay.PLAYER_HEALTH.id(),
            VanillaGuiOverlay.ARMOR_LEVEL.id(),
            VanillaGuiOverlay.CROSSHAIR.id(),
            VanillaGuiOverlay.FOOD_LEVEL.id(),
            VanillaGuiOverlay.VIGNETTE.id(),
            VanillaGuiOverlay.SPYGLASS.id(),
            VanillaGuiOverlay.HELMET.id(),
            VanillaGuiOverlay.FROSTBITE.id(),
            VanillaGuiOverlay.PORTAL.id(),
            VanillaGuiOverlay.AIR_LEVEL.id());

    /**
     * NeoForge's {@code CAMERA_OVERLAYS} layer on Forge 1.20.1. 1.21.1 hides it with the rest of the GUI (F1);
     * Forge 1.20.1 draws it whenever the GUI is drawn, which with F1 is while a screen is open.
     */
    private static final Set<ResourceLocation> CAMERA_OVERLAYS = Set.of(
            VanillaGuiOverlay.VIGNETTE.id(),
            VanillaGuiOverlay.SPYGLASS.id(),
            VanillaGuiOverlay.HELMET.id(),
            VanillaGuiOverlay.FROSTBITE.id(),
            VanillaGuiOverlay.PORTAL.id());

    private static final CameraAngles ANGLES = new CameraAngles();

    private ForgeClientEvents() {
    }

    static void register(IEventBus bus) {
        bus.addListener(ForgeClientEvents::onClientTick);
        bus.addListener(ForgeClientEvents::onRenderTick);
        bus.addListener(ForgeClientEvents::onPlayerTick);
        bus.addListener(ForgeClientEvents::onRenderLevelStage);
        bus.addListener(EventPriority.LOWEST, (RenderGuiEvent.Pre e) -> ClientEventHooks.onRenderGuiStart());
        bus.addListener(EventPriority.HIGHEST, (RenderGuiEvent.Post e) -> ClientEventHooks.onRenderGuiEnd());
        bus.addListener((RenderGuiEvent.Post e) -> ClientEventHooks.onRenderGuiOverlay(e.getGuiGraphics()));
        bus.addListener((ClientPlayerNetworkEvent.LoggingOut e) -> ClientEventHooks.onLoggingOut());
        bus.addListener((RecipesUpdatedEvent e) -> ClientEventHooks.onRecipesReceived(e.getRecipeManager()));
        bus.addListener((EntityJoinLevelEvent e) -> ClientEventHooks.onEntityJoinLevel(e.getEntity(), e.getLevel()));

        bus.addListener(ForgeClientEvents::onRenderNameTag);
        bus.addListener(ForgeClientEvents::onMouseScroll);
        bus.addListener(ForgeClientEvents::onInteractionKey);
        bus.addListener(ForgeClientEvents::onRenderHand);
        // The render events are generic, so they are registered by class.
        bus.addListener(EventPriority.NORMAL, false, RenderLivingEvent.Pre.class, ForgeClientEvents::onRenderLivingPre);
        bus.addListener(EventPriority.NORMAL, false, RenderLivingEvent.Post.class, ForgeClientEvents::onRenderLivingPost);
        bus.addListener(ForgeClientEvents::onRenderPlayerPre);

        bus.addListener(ForgeClientEvents::onCameraAngles);
        bus.addListener(ForgeClientEvents::onComputeFov);
        bus.addListener(ForgeClientEvents::onRenderGuiOverlay);
    }

    private static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            ClientEventHooks.onClientTickStart();
        } else {
            ClientEventHooks.onClientTickEnd();
        }
    }

    /** The frame's partial tick, which stays put while the game is paused, as NeoForge's render frame events give. */
    private static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            ClientEventHooks.onRenderFrameStart(event.renderTickTime);
        } else {
            ClientEventHooks.onRenderFrameEnd();
        }
    }

    /** Every player's tick start on the client, as NeoForge's {@code PlayerTickEvent.Pre} there. */
    private static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase == TickEvent.Phase.START && event.side.isClient()) {
            ClientEventHooks.onPlayerTickStart(event.player);
        }
    }

    /** Forge 1.20.1's pose stack holds the model-view matrix that NeoForge 1.21.1 passes on its own. */
    private static void onRenderLevelStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SKY) {
            ClientEventHooks.onSkyRendered(event.getProjectionMatrix(), event.getPoseStack().last().pose(),
                    event.getCamera());
        } else if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            ClientEventHooks.onParticlesRendered(event.getCamera(), event.getPartialTick(), event.getPoseStack());
        }
    }

    private static void onRenderNameTag(RenderNameTagEvent event) {
        if (ClientEventHooks.shouldHideNameTag(event.getEntity())) {
            event.setResult(Event.Result.DENY);
        }
    }

    private static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (ClientEventHooks.onMouseScroll(event.getScrollDelta())) {
            event.setCanceled(true);
        }
    }

    private static void onInteractionKey(InputEvent.InteractionKeyMappingTriggered event) {
        if (event.isAttack() && ClientEventHooks.onAttackKey()) {
            event.setSwingHand(false);
            event.setCanceled(true);
        }
    }

    private static void onRenderHand(RenderHandEvent event) {
        if (ClientEventHooks.shouldHideHand()) {
            event.setCanceled(true);
        }
    }

    private static void onRenderLivingPre(RenderLivingEvent.Pre<?, ?> event) {
        if (ClientEventHooks.onRenderLivingStart(event.getEntity(), event.getRenderer(), event.getPoseStack(),
                event.getMultiBufferSource(), event.getPackedLight(), event.getPartialTick())) {
            event.setCanceled(true);
        }
    }

    private static void onRenderLivingPost(RenderLivingEvent.Post<?, ?> event) {
        ClientEventHooks.onRenderLivingEnd(event.getEntity(), event.getPoseStack(), event.getMultiBufferSource(),
                event.getPartialTick());
    }

    private static void onRenderPlayerPre(RenderPlayerEvent.Pre event) {
        if (ClientEventHooks.shouldHidePlayer(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    private static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        ANGLES.set(event.getYaw(), event.getPitch(), event.getRoll());
        ClientEventHooks.adjustCameraAngles(ANGLES);
        event.setYaw(ANGLES.yaw());
        event.setPitch(ANGLES.pitch());
        event.setRoll(ANGLES.roll());
    }

    private static void onComputeFov(ViewportEvent.ComputeFov event) {
        event.setFOV(ClientEventHooks.adjustFov(event.getFOV(), event.getCamera()));
    }

    private static void onRenderGuiOverlay(RenderGuiOverlayEvent.Pre event) {
        ResourceLocation overlay = event.getOverlay().id();
        if (HIDDEN_OVERLAYS.contains(overlay) && ClientEventHooks.hidesVanillaHud()
                || CAMERA_OVERLAYS.contains(overlay) && Minecraft.getInstance().options.hideGui) {
            event.setCanceled(true);
        }
    }
}
