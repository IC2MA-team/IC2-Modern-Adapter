package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

/** Two directional tanks: cold input, hot output. No duplicate storage in a reactor chamber. */
public final class ReactorFluidHandler implements IFluidHandler {
    private final BlockEntity owner;
    public ReactorFluidHandler(BlockEntity owner) { this.owner = owner; }
    private ReactorBlockEntityBase core() {
        ReactorBlockEntityBase r = owner.isRemoved() ? null : ReactorFluidAccess.resolve(owner);
        return r != null && r.fluidMode() ? r : null;
    }
    @Override public int getTanks() { return 2; }
    @Override public FluidStack getFluidInTank(int tank) {
        var r = core(); if (r == null) return FluidStack.EMPTY;
        Ic2FluidKind kind = tank == 0 ? r.coldKind() : tank == 1 ? r.hotKind() : Ic2FluidKind.EMPTY;
        int amount = tank == 0 ? r.coldAmount() : tank == 1 ? r.hotAmount() : 0;
        return amount <= 0 || kind.isEmpty() ? FluidStack.EMPTY : new FluidStack(ReactorFluidAccess.fluid(kind),amount);
    }
    @Override public int getTankCapacity(int tank) { return tank >= 0 && tank < 2 && core() != null ? ReactorBlockEntityBase.TANK_CAPACITY : 0; }
    @Override public boolean isFluidValid(int tank, FluidStack stack) { return tank == 0 && ReactorBlockEntityBase.coldFluid(ReactorFluidAccess.kind(stack.getFluid())); }
    @Override public int fill(FluidStack stack, FluidAction action) {
        var r=core(); return r == null || stack.isEmpty() ? 0 : r.fillCold(ReactorFluidAccess.kind(stack.getFluid()),stack.getAmount(),action.simulate());
    }
    @Override public FluidStack drain(FluidStack stack, FluidAction action) {
        var r=core(); if (r == null || stack.isEmpty()) return FluidStack.EMPTY;
        Ic2FluidKind kind=ReactorFluidAccess.kind(stack.getFluid());
        int amount=r.drainHot(kind,stack.getAmount(),action.simulate());
        return amount <= 0 ? FluidStack.EMPTY : new FluidStack(ReactorFluidAccess.fluid(kind),amount);
    }
    @Override public FluidStack drain(int amount, FluidAction action) {
        var r=core(); if (r == null || r.hotKind().isEmpty() || amount <= 0) return FluidStack.EMPTY;
        return drain(new FluidStack(ReactorFluidAccess.fluid(r.hotKind()),amount),action);
    }
}
