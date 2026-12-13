package com.shipovskijkorp.ic2modernadapter.power;

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Fuel input only; tanks are consumed internally, not exposed as fluid sources. */
public final class PowerFluidHandler implements IFluidHandler {
    private final PowerUnitBlockEntityBase unit;
    public PowerFluidHandler(PowerUnitBlockEntityBase unit) { this.unit=unit; }
    @Override public int getTanks() { return unit.spec().outputTankCapacity()>0?2:1; }
    @Override public FluidStack getFluidInTank(int tank) {
        if(unit.isRemoved())return FluidStack.EMPTY;
        if(tank==0 && unit.tankAmount()>0)return new FluidStack(unit.tankFluid(),unit.tankAmount());
        if(tank==1 && unit.outputAmount()>0)return new FluidStack(unit.outputFluid(),unit.outputAmount());
        return FluidStack.EMPTY;
    }
    @Override public int getTankCapacity(int tank) { return unit.isRemoved()?0:tank==0?unit.spec().tankCapacity:tank==1?unit.spec().outputTankCapacity():0; }
    @Override public boolean isFluidValid(int tank,FluidStack stack) { return !stack.isEmpty() && unit.acceptsFluid(tank,stack.getFluid()); }
    @Override public int fill(FluidStack stack,FluidAction action) { return (isFluidValid(0,stack)||isFluidValid(1,stack))?unit.fill(stack.getFluid(),stack.getAmount(),action.simulate()):0; }
    @Override public FluidStack drain(FluidStack stack,FluidAction action) {
        if(stack.isEmpty())return FluidStack.EMPTY;
        int n=unit.drainOutput(stack.getFluid(),stack.getAmount(),action.simulate());
        return n>0?new FluidStack(stack.getFluid(),n):FluidStack.EMPTY;
    }
    @Override public FluidStack drain(int amount,FluidAction action) {
        if(unit.outputAmount()<=0)return FluidStack.EMPTY;
        return drain(new FluidStack(unit.outputFluid(),amount),action);
    }
}
