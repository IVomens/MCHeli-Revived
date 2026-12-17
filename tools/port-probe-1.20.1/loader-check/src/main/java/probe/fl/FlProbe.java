package probe.fl;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ChunkPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.world.ForgeChunkManager;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import net.minecraftforge.server.permission.events.PermissionGatherEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Touches the Forge APIs a forge loader module would use, then stops the server. */
@Mod("flprobe")
public final class FlProbe {
    private static final Logger LOG = LoggerFactory.getLogger("flprobe");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, "flprobe");
    private static final RegistryObject<Item> THING = ITEMS.register("thing", () -> new Item(new Item.Properties()));
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("flprobe", "main"), () -> "1", "1"::equals, "1"::equals);

    public FlProbe() {
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        ForgeChunkManager.setForcedChunkLoadingCallback("flprobe", (level, helper) -> { });
        CHANNEL.messageBuilder(Ping.class, 0)
                .encoder((m, buf) -> buf.writeVarInt(m.n()))
                .decoder(buf -> new Ping(buf.readVarInt()))
                .consumerMainThread((m, ctx) -> ctx.get().setPacketHandled(true))
                .add();
        MinecraftForge.EVENT_BUS.addListener((RegisterCommandsEvent e) -> LOG.info("flprobe: commands event"));
        MinecraftForge.EVENT_BUS.addListener((PermissionGatherEvent.Nodes e) -> LOG.info("flprobe: permission nodes event"));
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ServerTickEvent e) -> { });
        MinecraftForge.EVENT_BUS.addListener(this::started);
    }

    private void started(ServerStartedEvent event) {
        ServerLevel level = event.getServer().overworld();
        boolean forced = ForgeChunkManager.forceChunk(level, "flprobe", event.getServer().overworld().getSharedSpawnPos(),
                0, 0, true, true);
        String forgeVersion = ModList.get().getModContainerById("forge").map(c -> c.getModInfo().getVersion().toString()).orElse("?");
        LOG.info("FLPROBE OK forge={} item={} cap={} forced={} chunk={}", forgeVersion, THING.getId(),
                ForgeCapabilities.ITEM_HANDLER.getName(), forced, new ChunkPos(0, 0));
        event.getServer().halt(false);
    }

    record Ping(int n) {
    }
}
