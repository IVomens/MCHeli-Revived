package com.ivomens.mcheli.forge.client;

import com.ivomens.mcheli.client.render.ShaderRegistry;
import com.ivomens.mcheli.forge.ForgeClientEntry;
import com.ivomens.mcheli.forge.mixin.ItemAccessor;
import com.ivomens.mcheli.setup.client.ClientEventHooks;
import com.ivomens.mcheli.setup.client.HudLayers;
import com.ivomens.mcheli.setup.client.McheliClient;
import com.ivomens.mcheli.setup.client.MenuScreenBindings;
import com.ivomens.mcheli.setup.client.RenderRegistry;
import com.ivomens.mcheli.setup.client.item.ItemColorRegistration;
import com.ivomens.mcheli.setup.client.item.ItemModelRenderers;
import com.ivomens.mcheli.setup.client.item.LegacyModelLoader;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.RegisterShadersEvent;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

/**
 * Client-only wiring: mod-bus registration events plus the client game-bus listeners, as
 * {@code NeoForgeClientSetup}. What Forge 1.20.1 has no event for is done in the client setup event: the menu
 * screens (vanilla's {@code MenuScreens.register}) and the items' custom renderers (Forge's per-item render
 * properties). The fuel's client look is on its fluid type ({@code ForgeFluids}).
 */
public final class ForgeClientSetup implements ForgeClientEntry {

    @Override
    public void register(IEventBus modBus) {
        McheliClient.init();
        modBus.addListener(ForgeClientSetup::onRegisterRenderers);
        modBus.addListener((RegisterShadersEvent e) -> ShaderRegistry.init());
        modBus.addListener(ForgeClientSetup::onClientSetup);
        modBus.addListener(ForgeClientSetup::onRegisterGuiOverlays);
        modBus.addListener((RegisterClientReloadListenersEvent e) ->
                e.registerReloadListener(ClientEventHooks.soundReloadListener()));
        modBus.addListener((RegisterKeyMappingsEvent e) -> ClientEventHooks.keyMappings().forEach(e::register));
        modBus.addListener((RegisterColorHandlersEvent.Item e) -> ItemColorRegistration.register(e.getItemColors()));
        modBus.addListener((ModelEvent.RegisterAdditional e) -> ItemModelRenderers.onRegisterAdditionalModels());
        modBus.addListener(ForgeClientSetup::onModifyBakingResult);
        modBus.addListener((AddPackFindersEvent e) -> {
            if (e.getPackType() == PackType.CLIENT_RESOURCES) {
                e.addRepositorySource(LegacyModelLoader.packSource());
            }
        });

        ForgeClientEvents.register(MinecraftForge.EVENT_BUS);
    }

    private static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            MenuScreenBindings.register(MenuScreens::register);
            registerItemRenderers();
            McheliClient.onClientSetup();
        });
    }

    private static void onRegisterRenderers(EntityRenderersEvent.RegisterRenderers event) {
        RenderRegistry.RendererRegistrar registrar = new RenderRegistry.RendererRegistrar() {
            @Override
            public <T extends Entity> void registerEntityRenderer(EntityType<? extends T> type, EntityRendererProvider<T> provider) {
                event.registerEntityRenderer(type, provider);
            }

            @Override
            public <T extends BlockEntity> void registerBlockEntityRenderer(BlockEntityType<? extends T> type,
                                                                            BlockEntityRendererProvider<T> provider) {
                event.registerBlockEntityRenderer(type, provider);
            }
        };
        RenderRegistry.registerEntityRenderers(registrar);
        RenderRegistry.registerBlockEntityRenderers(registrar);
    }

    /**
     * The HUD above the camera overlays (NeoForge's {@code CAMERA_OVERLAYS}; on Forge 1.20.1 the last of them is the
     * portal), the top HUD above the chat, as on NeoForge.
     */
    private static void onRegisterGuiOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAbove(VanillaGuiOverlay.PORTAL.id(), HudLayers.HUD.getPath(),
                (gui, graphics, partialTick, width, height) -> HudLayers.renderHud(graphics, partialTick));
        event.registerAbove(VanillaGuiOverlay.CHAT_PANEL.id(), HudLayers.HUD_TOP.getPath(),
                (gui, graphics, partialTick, width, height) -> HudLayers.renderTop(graphics, partialTick));
    }

    /**
     * Gives each item with a custom renderer Forge's render properties for it. NeoForge registers them from a client
     * event; Forge 1.20.1 asks the item itself ({@code Item.initializeClient}, which the shared items cannot
     * override), and reads them on the first render, after this.
     */
    private static void registerItemRenderers() {
        RenderRegistry.registerItemRenderers((renderer, items) -> {
            IClientItemExtensions extensions = new IClientItemExtensions() {
                @Override
                public @NotNull BlockEntityWithoutLevelRenderer getCustomRenderer() {
                    return renderer.get();
                }
            };
            for (Item item : items) {
                ((ItemAccessor) item).mcheli$setRenderProperties(extensions);
            }
        });
    }

    /**
     * Forge 1.20.1 keys the baked models by {@code ResourceLocation}; the item models among them are
     * {@code ModelResourceLocation}s (a subclass on 1.20.1), which are the only ones the shared code reads and writes.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void onModifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> models = (Map) event.getModels();
        ItemModelRenderers.onModelsBaked(models, ForgeItemBakedModel::new);
    }
}
