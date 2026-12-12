package com.shipovskijkorp.ic2modernadapter.storage;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;

public final class StorageFluidHandler implements IFluidHandler {
    private final java.util.List<com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir> tanks;
    public StorageFluidHandler(com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir tank) { this(java.util.List.of(tank)); }
    public StorageFluidHandler(java.util.List<com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir> tanks) { this.tanks=java.util.List.copyOf(tanks); }
    private static CompoundTag data(FluidStack stack) { CustomData tag = stack.get(DataComponents.CUSTOM_DATA);
        return tag == null ? new CompoundTag() : tag.copyTag(); }
    private static FluidStack make(Fluid fluid, int amount, CompoundTag data) {
        if (amount <= 0) return FluidStack.EMPTY;
        FluidStack result = new FluidStack(fluid,amount);
        if (!data.isEmpty()) result.set(DataComponents.CUSTOM_DATA, CustomData.of(data.copy()));
        return result;
    }
    private static boolean supported(FluidStack stack) { return FluidStack.isSameFluidSameComponents(stack, make(stack.getFluid(), stack.getAmount(), data(stack))); }
    @Override public int getTanks() { return tanks.isEmpty() || tanks.get(0).isRemoved() || tanks.get(0).fluidCapacity()<=0 ? 0:tanks.size(); }
    @Override public FluidStack getFluidInTank(int index) {
        if(index<0||index>=getTanks()) return FluidStack.EMPTY;
        var tank=tanks.get(index); return make(tank.fluid(),tank.amount(),tank.variant());
    }
    @Override public int getTankCapacity(int index) { return index>=0&&index<getTanks()?tanks.get(index).fluidCapacity():0; }
    @Override public boolean isFluidValid(int index, FluidStack stack) {
        if(index<0||index>=getTanks()||stack.isEmpty()||!supported(stack)) return false;
        var tank=tanks.get(index);
        return !(tank instanceof com.shipovskijkorp.ic2modernadapter.upgrade.MachineTankView view) || view.acceptsFluid(stack.getFluid(),data(stack));
    }
    @Override public int fill(FluidStack stack, FluidAction action) {
        if(getTanks()==0||stack.isEmpty()||!supported(stack)) return 0;
        int moved=0; var tag=data(stack);
        for(var tank:tanks) {
            int accepted=tank.fill(stack.getFluid(),tag,stack.getAmount()-moved,!action.execute());
            if(accepted>0&&action.execute()) tank.fluidChanged();
            moved+=accepted; if(moved>=stack.getAmount())break;
        }
        return moved;
    }
    @Override public FluidStack drain(FluidStack stack, FluidAction action) {
        if(getTanks()==0||stack.isEmpty()||!supported(stack))return FluidStack.EMPTY;
        return drainInternal(stack.getFluid(),data(stack),stack.getAmount(),action);
    }
    @Override public FluidStack drain(int max, FluidAction action) { return drainInternal(null,null,max,action); }
    private FluidStack drainInternal(Fluid requested,CompoundTag requestedData,int max,FluidAction action) {
        if(getTanks()==0||max<=0)return FluidStack.EMPTY;
        for(var tank:tanks){
            Fluid fluid=tank.fluid(); CompoundTag variant=tank.variant();
            int moved=tank.drain(requested,requestedData,max,!action.execute());
            if(moved<=0)continue;
            if(action.execute())tank.fluidChanged();
            return make(fluid,moved,variant);
        }
        return FluidStack.EMPTY;
    }
}
