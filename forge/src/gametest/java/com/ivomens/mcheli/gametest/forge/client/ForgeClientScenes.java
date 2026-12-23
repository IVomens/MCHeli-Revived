package com.ivomens.mcheli.gametest.forge.client;

import com.ivomens.mcheli.gametest.client.ClientSceneHooks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Passes the client game events on to the client scenes, on the physical client only. */
@Mod.EventBusSubscriber(modid = "mcheli", value = Dist.CLIENT)
public final class ForgeClientScenes {

    private ForgeClientScenes() {
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientSceneHooks.onServerTickEnd(event.getServer());
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientSceneHooks.onClientTickEnd();
        }
    }

    @SubscribeEvent
    public static void onRenderTick(TickEvent.RenderTickEvent event) {
        if (event.phase == TickEvent.Phase.START) {
            ClientSceneHooks.onFrameStart();
        } else {
            ClientSceneHooks.onFrameEnd();
        }
    }

    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        ClientSceneHooks.onRenderLiving(event.getEntity());
    }

    @SubscribeEvent
    public static void onRenderStage(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_ENTITIES) {
            ClientSceneHooks.onEntitiesRendered(event.getCamera());
        }
    }
}
