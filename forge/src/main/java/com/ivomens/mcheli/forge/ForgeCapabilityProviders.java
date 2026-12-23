package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.aircraft.AircraftEntity;
import com.ivomens.mcheli.aircraft.AircraftEntityTypes;
import com.ivomens.mcheli.block.ChargerBlockEntity;
import com.ivomens.mcheli.block.ModBlockEntities;
import com.ivomens.mcheli.entity.InventoryEntity;
import com.ivomens.mcheli.util.Ids;
import com.ivomens.mcheli.world.WorldEntityTypes;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

/**
 * Offers MCHeli's inventories, fuel tanks and the charger to other mods, as the NeoForge module does: the entity
 * inventories as item handlers, aircraft fuel tanks as fluid handlers and the charger as an energy storage, on
 * the same entity and block entity types.
 * <p>
 * NeoForge 1.21.1 registers a capability per type centrally; Forge 1.20.1 attaches a provider to each object as
 * it is constructed. The providers keep one {@link LazyOptional} per capability, invalidated when the object goes
 * away, and their handlers read the object's current inventory or tank on every call, so a cached capability never
 * goes stale. The attach events fire for every entity and block entity; the type check is the only work done for
 * any that is not MCHeli's.
 */
final class ForgeCapabilityProviders {

    private static final ResourceLocation STORAGE = Ids.of("storage");

    private ForgeCapabilityProviders() {
    }

    static void register(IEventBus bus) {
        bus.addGenericListener(Entity.class, ForgeCapabilityProviders::onAttachEntity);
        bus.addGenericListener(BlockEntity.class, ForgeCapabilityProviders::onAttachBlockEntity);
    }

    /** Called from the entity's constructor: only the type is known yet, so nothing else of it is read here. */
    private static void onAttachEntity(AttachCapabilitiesEvent<Entity> event) {
        Entity entity = event.getObject();
        EntityType<?> type = entity.getType();
        if (isAircraft(type) && entity instanceof AircraftEntity aircraft) {
            attach(event, new EntityStorage(aircraft, aircraft));
        } else if (isInventory(type) && entity instanceof InventoryEntity inventory) {
            attach(event, new EntityStorage(inventory, null));
        }
    }

    private static void onAttachBlockEntity(AttachCapabilitiesEvent<BlockEntity> event) {
        if (event.getObject().getType() == ModBlockEntities.CHARGER.get()
                && event.getObject() instanceof ChargerBlockEntity charger) {
            ChargerEnergy provider = new ChargerEnergy(LazyOptional.of(() -> new ForgeEnergyHelper.ToForge(charger)));
            event.addCapability(STORAGE, provider);
            event.addListener(provider.energy::invalidate);
        }
    }

    private static boolean isAircraft(EntityType<?> type) {
        return type == AircraftEntityTypes.HELI.get() || type == AircraftEntityTypes.PLANE.get()
                || type == AircraftEntityTypes.SHIP.get() || type == AircraftEntityTypes.TANK.get()
                || type == AircraftEntityTypes.VEHICLE.get();
    }

    private static boolean isInventory(EntityType<?> type) {
        return type == WorldEntityTypes.CONTAINER.get() || type == WorldEntityTypes.UAV_STATION.get();
    }

    private static void attach(AttachCapabilitiesEvent<Entity> event, EntityStorage storage) {
        event.addCapability(STORAGE, storage);
        event.addListener(storage::invalidate);
    }

    /** The item handler of an inventory entity, and the fluid handler of an aircraft's fuel tank. */
    private static final class EntityStorage implements ICapabilityProvider {

        @Nullable
        private final AircraftEntity aircraft;
        private final LazyOptional<IItemHandler> items;
        private final LazyOptional<IFluidHandler> fuel;

        EntityStorage(InventoryEntity entity, @Nullable AircraftEntity aircraft) {
            this.aircraft = aircraft;
            this.items = LazyOptional.of(() -> new ItemSlotsHandler(entity));
            this.fuel = aircraft == null ? LazyOptional.empty()
                    : LazyOptional.of(() -> new FluidTankHandler(() -> aircraft.fuel().fluidTank()));
        }

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            if (capability == ForgeCapabilities.ITEM_HANDLER) {
                return this.items.cast();
            }
            // as on NeoForge, an aircraft without a fuel tank has no fluid handler
            if (capability == ForgeCapabilities.FLUID_HANDLER && this.aircraft != null
                    && this.aircraft.fuel().fluidTank() != null) {
                return this.fuel.cast();
            }
            return LazyOptional.empty();
        }

        void invalidate() {
            this.items.invalidate();
            this.fuel.invalidate();
        }
    }

    /** The charger's energy storage, on every side. */
    private record ChargerEnergy(LazyOptional<IEnergyStorage> energy) implements ICapabilityProvider {

        @Override
        public <T> LazyOptional<T> getCapability(Capability<T> capability, @Nullable Direction side) {
            return capability == ForgeCapabilities.ENERGY ? this.energy.cast() : LazyOptional.empty();
        }
    }
}
