package com.shipovskijkorp.ic2modernadapter.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public final class StorageFluidHandler implements IFluidHandler {
    private final com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir tank;
    public StorageFluidHandler(com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir tank) { this.tank=tank; }
    private static CompoundTag data(FluidStack stack) { CustomData tag = stack.get(DataComponents.CUSTOM_DATA);
        return tag == null ? new CompoundTag() : tag.copyTag(); }
    private static FluidStack make(Fluid fluid, int amount, CompoundTag data) {
        if (amount <= 0) return FluidStack.EMPTY;
        FluidStack result = new FluidStack(fluid,amount);
        if (!data.isEmpty()) result.set(DataComponents.CUSTOM_DATA, CustomData.of(data.copy()));
        return result;
    }
    private static boolean supported(FluidStack stack) { return FluidStack.isSameFluidSameComponents(stack, make(stack.getFluid(), stack.getAmount(), data(stack))); }
    @Override public int getTanks() { return tank.isRemoved() || tank.fluidCapacity() <= 0 ? 0 : 1; }
    @Override public FluidStack getFluidInTank(int index) {
        return index == 0 && getTanks() > 0 ? make(tank.fluid(), tank.amount(), tank.variant()) : FluidStack.EMPTY;
    }
    @Override public int getTankCapacity(int index) { return index==0 && getTanks()>0 ? tank.fluidCapacity() : 0; }
    @Override public boolean isFluidValid(int index, FluidStack stack) {
        return index == 0 && getTanks()>0 && !stack.isEmpty() && supported(stack);
    }
    @Override public int fill(FluidStack stack, FluidAction action) {
        if (getTanks()==0 || stack.isEmpty() || !supported(stack)) return 0;
        int moved=tank.fill(stack.getFluid(),data(stack),stack.getAmount(),!action.execute());
        if (moved>0 && action.execute()) tank.fluidChanged();
        return moved;
    }
    @Override public FluidStack drain(FluidStack stack, FluidAction action) {
        if (getTanks()==0 || stack.isEmpty() || !supported(stack)) return FluidStack.EMPTY;
        return drainInternal(stack.getFluid(),data(stack),stack.getAmount(),action);
    }
    @Override public FluidStack drain(int max, FluidAction action) { return drainInternal(null,null,max,action); }
    private FluidStack drainInternal(Fluid requested, CompoundTag requestedData, int max, FluidAction action) {
        if (getTanks()==0) return FluidStack.EMPTY;
        Fluid fluid=tank.fluid(); CompoundTag variant=tank.variant();
        int moved=tank.drain(requested,requestedData,max,!action.execute());
        if (moved>0 && action.execute()) tank.fluidChanged();
        return make(fluid,moved,variant);
    }
}
