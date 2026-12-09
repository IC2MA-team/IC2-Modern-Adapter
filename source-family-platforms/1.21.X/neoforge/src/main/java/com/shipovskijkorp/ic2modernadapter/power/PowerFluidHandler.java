package com.shipovskijkorp.ic2modernadapter.power;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Fuel input only; tanks are consumed internally, not exposed as fluid sources. */
public final class PowerFluidHandler implements IFluidHandler {
    private final PowerUnitBlockEntityBase unit;
    public PowerFluidHandler(PowerUnitBlockEntityBase unit) { this.unit=unit; }
    @Override public int getTanks() { return 1; }
    @Override public FluidStack getFluidInTank(int tank) {
        return tank==0 && !unit.isRemoved() && unit.tankAmount()>0 ? new FluidStack(unit.tankFluid(),unit.tankAmount()) : FluidStack.EMPTY;
    }
    @Override public int getTankCapacity(int tank) { return tank==0 && !unit.isRemoved()?unit.spec().tankCapacity:0; }
    @Override public boolean isFluidValid(int tank,FluidStack stack) { return tank==0 && !stack.isEmpty() && PowerFuel.forFluid(unit.spec(),stack.getFluid())!=null; }
    @Override public int fill(FluidStack stack,FluidAction action) { return isFluidValid(0,stack)?unit.fill(stack.getFluid(),stack.getAmount(),action.simulate()):0; }
    @Override public FluidStack drain(FluidStack stack,FluidAction action) { return FluidStack.EMPTY; }
    @Override public FluidStack drain(int amount,FluidAction action) { return FluidStack.EMPTY; }
}
