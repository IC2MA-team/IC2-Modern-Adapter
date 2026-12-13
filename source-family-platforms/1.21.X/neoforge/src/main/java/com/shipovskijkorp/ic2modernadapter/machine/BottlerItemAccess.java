package com.shipovskijkorp.ic2modernadapter.machine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.component.CustomData;

/** Execute the native container operation only on a private copy. */
public final class BottlerItemAccess {
    private static IFluidHandlerItem handler(ItemStack stack) {
        if (stack.isEmpty()) return null;
        ItemStack copy = stack.copyWithCount(1);
        return copy.getCapability(Capabilities.FluidHandler.ITEM);
    }
    private static CompoundTag data(FluidStack stack) { CustomData tag = stack.get(DataComponents.CUSTOM_DATA); return tag == null ? new CompoundTag() : tag.copyTag(); }
    private static FluidStack make(Fluid fluid, int amount, CompoundTag data) {
        FluidStack stack = new FluidStack(fluid, amount);
        if (!data.isEmpty()) stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data.copy()));
        return stack;
    }
    private static boolean supported(FluidStack stack) { return FluidStack.isSameFluidSameComponents(stack, make(stack.getFluid(), stack.getAmount(), data(stack))); }
    public static BottlerTransfer drain(ItemStack stack, Fluid fluid, CompoundTag variant) {
        IFluidHandlerItem handler = handler(stack);
        if (handler == null) return null;
        FluidStack drained = fluid == null ? handler.drain(Integer.MAX_VALUE, IFluidHandler.FluidAction.EXECUTE)
                : handler.drain(make(fluid,Integer.MAX_VALUE,variant), IFluidHandler.FluidAction.EXECUTE);
        if (drained.isEmpty() || !supported(drained)) return null;
        boolean empty = handler.drain(Integer.MAX_VALUE,IFluidHandler.FluidAction.SIMULATE).isEmpty();
        return new BottlerTransfer(drained.getFluid(), data(drained), drained.getAmount(), handler.getContainer().copy(), empty);
    }
    public static BottlerTransfer fill(ItemStack stack, Fluid fluid, CompoundTag variant, int available) {
        if (fluid == null || available <= 0) return null;
        IFluidHandlerItem handler = handler(stack);
        if (handler == null) return null;
        int accepted = handler.fill(make(fluid,available,variant), IFluidHandler.FluidAction.EXECUTE);
        if (accepted <= 0 || accepted > available) return null;
        boolean full = handler.fill(make(fluid,Integer.MAX_VALUE,variant), IFluidHandler.FluidAction.SIMULATE) <= 0;
        return new BottlerTransfer(fluid, variant.copy(), accepted, handler.getContainer().copy(), full);
    }
    public static boolean canFill(ItemStack stack) {
        IFluidHandlerItem handler = handler(stack);
        if (handler == null) return false;
        for (int i=0; i<handler.getTanks(); i++) {
            if (handler.getFluidInTank(i).getAmount() < handler.getTankCapacity(i)) return true;
        }
        return false;
    }
    private BottlerItemAccess() { }
}
