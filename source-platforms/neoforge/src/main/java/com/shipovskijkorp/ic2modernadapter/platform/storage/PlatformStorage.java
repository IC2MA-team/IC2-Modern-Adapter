package com.shipovskijkorp.ic2modernadapter.platform.storage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.capabilities.Capabilities;

public final class PlatformStorage {
    private PlatformStorage() {}
    public static ItemStorage items(Level level, BlockPos pos, Direction side) {
        if (level == null || pos == null) return null;
        IItemHandler handler = findItems(level, pos, side);
        if (handler == null) return null;
        return new CapabilityItemStorage(new CapabilityItemStorage.Access() {
            public int slots() { return handler.getSlots(); }
            public ItemStack inSlot(int slot) { return handler.getStackInSlot(slot); }
            public ItemStack insert(int slot, ItemStack stack, boolean simulate) { return handler.insertItem(slot, stack, simulate); }
            public ItemStack extract(int slot, int count, boolean simulate) { return handler.extractItem(slot, count, simulate); }
        });
    }
    public static FluidStorage fluids(Level level, BlockPos pos, Direction side) {
        if (level == null || pos == null) return null;
        IFluidHandler handler = findFluids(level, pos, side);
        return wrapFluids(handler);
    }
    public static FluidStorage wrapFluids(IFluidHandler handler) {
        if (handler == null) return null;
        return new CapabilityFluidStorage<FluidStack>(new CapabilityFluidStorage.Access<FluidStack>() {
            public Object identity() { return handler; }
            public int tanks() { return handler.getTanks(); }
            public FluidStack inTank(int tank) { return handler.getFluidInTank(tank); }
            public FluidStack create(Fluid fluid,int amount) {return new FluidStack(fluid,amount);}
            public FluidStack create(Fluid fluid,int amount,net.minecraft.nbt.CompoundTag data) {
                FluidStack stack = new FluidStack(fluid, amount);
                if (data != null && !data.isEmpty()) stack.set(DataComponents.CUSTOM_DATA, CustomData.of(data.copy()));
                return stack;
            }
            public boolean empty(FluidStack stack) { return stack.isEmpty(); }
            public Fluid fluid(FluidStack stack) { return stack.getFluid(); }
            public int amount(FluidStack stack) { return stack.getAmount(); }
            public FluidStack withAmount(FluidStack stack, int amount) { FluidStack copy = stack.copy(); copy.setAmount(amount); return copy; }
            public FluidStack drain(FluidStack stack, boolean simulate) { return handler.drain(stack, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE); }
            public int fill(FluidStack stack, boolean simulate) { return handler.fill(stack, simulate ? FluidAction.SIMULATE : FluidAction.EXECUTE); }
        });
    }
    private static IItemHandler findItems(Level level, BlockPos pos, Direction side) {
        return level.getCapability(Capabilities.ItemHandler.BLOCK, pos, side);
    }
    private static IFluidHandler findFluids(Level level, BlockPos pos, Direction side) {
        return level.getCapability(Capabilities.FluidHandler.BLOCK, pos, side);
    }
}
