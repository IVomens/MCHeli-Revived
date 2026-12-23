package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.Services;
import com.ivomens.mcheli.util.Ids;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * The aircraft fuel fluid {@code mcheli:mch_fuel} (still/flowing fluid, block and bucket), as in the NeoForge
 * module. Aircraft accept it through their fluid-handler capability; fuel names resolve to {@code mcheli:<name>}
 * first.
 * <p>
 * Forge 1.20.1 takes a fluid type's client look from {@link FluidType#initializeClient} (NeoForge 1.21.1 from a
 * client event): it renders with the water textures, tinted brown. That method only runs on the client, and the
 * extension names no client class, so a dedicated server loads this class unchanged.
 */
public final class ForgeFluids {

    public static final String MCH_FUEL_NAME = "mch_fuel";
    public static final int FUEL_COLOR = 0xCC8A5A2B;

    private static final ResourceLocation WATER_STILL = Ids.vanilla("block/water_still");
    private static final ResourceLocation WATER_FLOW = Ids.vanilla("block/water_flow");

    public static final Supplier<FluidType> MCH_FUEL_TYPE = Services.REGISTRY.register(ForgeRegistries.Keys.FLUID_TYPES,
            MCH_FUEL_NAME, () -> new FuelType(FluidType.Properties.create()
                    .descriptionId("fluid.mcheli.mch_fuel")
                    .density(800)
                    .viscosity(1200)
                    .canExtinguish(false)
                    .supportsBoating(true)));

    public static final Supplier<ForgeFlowingFluid.Source> MCH_FUEL = Services.REGISTRY.register(Registries.FLUID,
            MCH_FUEL_NAME, () -> new ForgeFlowingFluid.Source(properties()));
    public static final Supplier<ForgeFlowingFluid.Flowing> MCH_FUEL_FLOWING = Services.REGISTRY.register(Registries.FLUID,
            MCH_FUEL_NAME + "_flowing", () -> new ForgeFlowingFluid.Flowing(properties()));

    public static final Supplier<LiquidBlock> MCH_FUEL_BLOCK = Services.REGISTRY.register(Registries.BLOCK, MCH_FUEL_NAME,
            () -> new LiquidBlock(MCH_FUEL, BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BROWN)
                    .replaceable().noCollission().strength(100.0F).pushReaction(PushReaction.DESTROY).noLootTable().liquid()));

    public static final Supplier<BucketItem> MCH_FUEL_BUCKET = Services.REGISTRY.register(Registries.ITEM, MCH_FUEL_NAME + "_bucket",
            () -> new BucketItem(MCH_FUEL, new Item.Properties().craftRemainder(Items.BUCKET).stacksTo(1)));

    private ForgeFluids() {}

    /** Loading the class registers the fluid, its block and its bucket. */
    static void init() {
    }

    private static ForgeFlowingFluid.Properties properties() {
        return new ForgeFlowingFluid.Properties(MCH_FUEL_TYPE, MCH_FUEL, MCH_FUEL_FLOWING)
                .bucket(MCH_FUEL_BUCKET).block(MCH_FUEL_BLOCK).slopeFindDistance(3).levelDecreasePerBlock(2);
    }

    /** The fuel's fluid type, with its client look. */
    private static final class FuelType extends FluidType {

        FuelType(Properties properties) {
            super(properties);
        }

        @Override
        public void initializeClient(Consumer<IClientFluidTypeExtensions> consumer) {
            consumer.accept(new IClientFluidTypeExtensions() {
                @Override
                public ResourceLocation getStillTexture() {
                    return WATER_STILL;
                }

                @Override
                public ResourceLocation getFlowingTexture() {
                    return WATER_FLOW;
                }

                @Override
                public int getTintColor() {
                    return FUEL_COLOR;
                }
            });
        }
    }
}
