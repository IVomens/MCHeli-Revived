package com.ivomens.mcheli.forge;

import com.ivomens.mcheli.platform.FluidAmount;
import com.ivomens.mcheli.platform.FluidTank;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;

import java.util.function.Supplier;

/**
 * A {@link FluidTank} as a Forge fluid handler with one tank. Fluid NBT is not kept.
 * <p>
 * Forge caches a capability, so the handler asks for the tank on every call (an aircraft's tank comes and goes
 * with its spec), as NeoForge's capability does on every query. The supplier gives null while there is no tank;
 * then the handler has no tanks and takes nothing.
 */
record FluidTankHandler(Supplier<FluidTank> tankSource) implements IFluidHandler {

    static FluidAmount toAmount(FluidStack stack) {
        return stack.isEmpty() ? FluidAmount.EMPTY : new FluidAmount(stack.getFluid(), stack.getAmount());
    }

    static FluidStack toStack(FluidAmount amount) {
        return amount.isEmpty() ? FluidStack.EMPTY : new FluidStack(amount.fluid(), amount.amount());
    }

    @Override
    public int getTanks() {
        return this.tankSource.get() == null ? 0 : 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        FluidTank current = this.tankSource.get();
        return current == null ? FluidStack.EMPTY : toStack(current.getContents());
    }

    @Override
    public int getTankCapacity(int tank) {
        FluidTank current = this.tankSource.get();
        return current == null ? 0 : current.getCapacity();
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        FluidTank current = this.tankSource.get();
        return current != null && current.isFluidValid(toAmount(stack));
    }

    @Override
    public int fill(FluidStack resource, FluidAction action) {
        FluidTank current = this.tankSource.get();
        return current == null ? 0 : current.fill(toAmount(resource), action.simulate());
    }

    @Override
    public FluidStack drain(FluidStack resource, FluidAction action) {
        FluidTank current = this.tankSource.get();
        return current == null ? FluidStack.EMPTY : toStack(current.drain(toAmount(resource), action.simulate()));
    }

    @Override
    public FluidStack drain(int maxDrain, FluidAction action) {
        FluidTank current = this.tankSource.get();
        return current == null ? FluidStack.EMPTY : toStack(current.drain(maxDrain, action.simulate()));
    }
}
