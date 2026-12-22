package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.EnergyHelper;
import com.ivomens.mcheli.platform.EnergyStore;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;

import javax.annotation.Nullable;

/** Item energy through Forge's energy capability; FE and MCHeli's unit are the same. */
public class ForgeEnergyHelper implements EnergyHelper {

    @Nullable
    @Override
    public EnergyStore getItemEnergy(ItemStack stack) {
        IEnergyStorage storage = stack.getCapability(ForgeCapabilities.ENERGY).orElse(null);
        return storage == null ? null : new FromForge(storage);
    }

    /** A MCHeli energy store (the charger) as a Forge energy storage. */
    record ToForge(EnergyStore store) implements IEnergyStorage {

        @Override
        public int receiveEnergy(int toReceive, boolean simulate) {
            return this.store.receive(toReceive, simulate);
        }

        @Override
        public int extractEnergy(int toExtract, boolean simulate) {
            return this.store.extract(toExtract, simulate);
        }

        @Override
        public int getEnergyStored() {
            return this.store.getStored();
        }

        @Override
        public int getMaxEnergyStored() {
            return this.store.getCapacity();
        }

        @Override
        public boolean canExtract() {
            return this.store.canExtract();
        }

        @Override
        public boolean canReceive() {
            return this.store.canReceive();
        }
    }

    private record FromForge(IEnergyStorage storage) implements EnergyStore {

        @Override
        public int receive(int maxReceive, boolean simulate) {
            return this.storage.receiveEnergy(maxReceive, simulate);
        }

        @Override
        public int extract(int maxExtract, boolean simulate) {
            return this.storage.extractEnergy(maxExtract, simulate);
        }

        @Override
        public int getStored() {
            return this.storage.getEnergyStored();
        }

        @Override
        public int getCapacity() {
            return this.storage.getMaxEnergyStored();
        }

        @Override
        public boolean canReceive() {
            return this.storage.canReceive();
        }

        @Override
        public boolean canExtract() {
            return this.storage.canExtract();
        }
    }
}
