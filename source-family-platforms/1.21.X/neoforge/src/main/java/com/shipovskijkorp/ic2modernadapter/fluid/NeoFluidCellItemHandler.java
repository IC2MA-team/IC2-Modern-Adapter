package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellHandlerLogic;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import com.shipovskijkorp.ic2modernadapter.fluid.PortableFluidTank;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;

/** NeoForge item capability for the universal IC2 fluid cell. */
public final class NeoFluidCellItemHandler implements IFluidHandlerItem {
    private ItemStack container;

    public NeoFluidCellItemHandler(ItemStack container) {
        this.container = PortableFluidTank.isTank(container) ? container : container.copy();
    }

    @Override
    public int getTanks() {
        return 1;
    }

    @Override
    public FluidStack getFluidInTank(int tank) {
        if (tank != 0) return FluidStack.EMPTY;
        if (PortableFluidTank.isTank(container)) {
            int amount = PortableFluidTank.stored(container);
            return amount == 0 || PortableFluidTank.fluid(container) == Fluids.EMPTY ? FluidStack.EMPTY : new FluidStack(PortableFluidTank.fluid(container), amount);
        }
        FluidCellData.Contents contents = FluidCellData.read(container);
        int amount = contents.amountMillibuckets();
        if (contents.isEmpty() || amount <= 0) return FluidStack.EMPTY;
        FluidStack result = new FluidStack(contents.fluid(), amount);
        if (!contents.fluidData().isEmpty()) result.set(DataComponents.CUSTOM_DATA, CustomData.of(contents.fluidData()));
        return result;
    }

    @Override
    public int getTankCapacity(int tank) {
        return tank == 0 ? (PortableFluidTank.isTank(container) ? PortableFluidTank.capacity(container) : FluidCellData.CAPACITY_MILLIBUCKETS) : 0;
    }

    @Override
    public boolean isFluidValid(int tank, FluidStack stack) {
        return tank == 0 && stack != null && !stack.isEmpty()
                && (PortableFluidTank.isTank(container) ? PortableFluidTank.accepts(container, stack.getFluid()) : FluidCellHandlerLogic.canFill(container, stack.getFluid()));
    }

    @Override
    public int fill(FluidStack resource, IFluidHandler.FluidAction action) {
        if (container.getCount() != 1 || resource == null || resource.isEmpty() || !supported(resource)) return 0;
        if (PortableFluidTank.isTank(container)) return customData(resource).isEmpty()
                ? PortableFluidTank.fill(container, resource.getFluid(), resource.getAmount(), !action.execute()) : 0;
        FluidCellHandlerLogic.FillResult result = FluidCellHandlerLogic.fill(container,
                resource.getFluid(), resource.getAmount(), customData(resource));
        if (action.execute() && result.amountMillibuckets() > 0) container = result.container();
        return result.amountMillibuckets();
    }

    @Override
    public FluidStack drain(FluidStack resource, IFluidHandler.FluidAction action) {
        if (container.getCount() != 1 || resource == null || resource.isEmpty() || !supported(resource)) return FluidStack.EMPTY;
        return drainInternal(resource.getFluid(), resource.getAmount(), customData(resource), action);
    }

    @Override
    public FluidStack drain(int maxDrain, IFluidHandler.FluidAction action) {
        return drainInternal(null, maxDrain, null, action);
    }

    private FluidStack drainInternal(net.minecraft.world.level.material.Fluid requestedFluid, int maxDrain,
            CompoundTag requestedData, IFluidHandler.FluidAction action) {
        if (container.getCount() != 1) return FluidStack.EMPTY;
        if (PortableFluidTank.isTank(container)) {
            if ((requestedFluid != null && !PortableFluidTank.accepts(container, requestedFluid)) || (requestedData != null && !requestedData.isEmpty())) return FluidStack.EMPTY;
            var fuel = PortableFluidTank.fluid(container);
            if (fuel == Fluids.EMPTY) return FluidStack.EMPTY;
            int amount = PortableFluidTank.drain(container, maxDrain, !action.execute());
            return amount == 0 ? FluidStack.EMPTY : new FluidStack(fuel, amount);
        }
        FluidCellData.Contents contents = FluidCellData.read(container);
        FluidCellHandlerLogic.DrainResult result = FluidCellHandlerLogic.drain(
                container, requestedFluid, requestedData, maxDrain);
        if (result.amountMillibuckets() <= 0 || result.fluid() == Fluids.EMPTY) return FluidStack.EMPTY;
        if (action.execute()) container = result.container();
        FluidStack drained = new FluidStack(result.fluid(), result.amountMillibuckets());
        if (!contents.fluidData().isEmpty()) drained.set(DataComponents.CUSTOM_DATA, CustomData.of(contents.fluidData()));
        return drained;
    }

    private static boolean supported(FluidStack stack) {
        FluidStack clean = new FluidStack(stack.getFluid(), stack.getAmount());
        CompoundTag tag = customData(stack);
        if (!tag.isEmpty()) clean.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
        return FluidStack.isSameFluidSameComponents(stack, clean);
    }

    private static CompoundTag customData(FluidStack stack) {
        CustomData data = stack.get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    @Override
    public ItemStack getContainer() {
        return container;
    }
}
