package com.shipovskijkorp.ic2modernadapter.machine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.fluids.capability.IFluidHandlerItem;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

/** Execute the native container operation only on a private copy. */
public final class BottlerItemAccess {
    private static IFluidHandlerItem handler(ItemStack stack) {
        if (stack.isEmpty()) return null;
        ItemStack copy = stack.copyWithCount(1);
        return copy.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).orElse(null);
    }
    private static CompoundTag data(FluidStack stack) { return stack.getTag() == null ? new CompoundTag() : stack.getTag().copy(); }
    private static FluidStack make(Fluid fluid, int amount, CompoundTag data) {
        FluidStack stack = new FluidStack(fluid, amount);
        if (!data.isEmpty()) stack.setTag(data.copy());
        return stack;
    }
    private static boolean supported(FluidStack stack) { return true; }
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
