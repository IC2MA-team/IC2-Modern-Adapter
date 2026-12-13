package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Shared mutation rules for the platform-specific item fluid handlers. */
public final class FluidCellHandlerLogic {
    private FluidCellHandlerLogic() {}

    public record FillResult(int amountMillibuckets, ItemStack container) {}
    public record DrainResult(Fluid fluid, int amountMillibuckets, ItemStack container) {}

    public static boolean canFill(ItemStack container, Fluid fluid) {
        if (!FluidCellData.isFluidCell(container) || fluid == null || fluid == Fluids.EMPTY) return false;
        Fluid normalized = FluidCellData.normalizeFluid(fluid);
        FluidCellData.Contents contents = FluidCellData.read(container);
        return contents.isEmpty() || contents.fluid() == normalized;
    }

    public static FillResult fill(ItemStack container, Fluid fluid, int offeredMillibuckets) {
        FluidCellData.Contents contents = FluidCellData.read(container);
        return fill(container, fluid, offeredMillibuckets,
                contents.isEmpty() ? new net.minecraft.nbt.CompoundTag() : contents.fluidData());
    }

    public static FillResult fill(ItemStack container, Fluid fluid, int offeredMillibuckets,
            net.minecraft.nbt.CompoundTag fluidData) {
        if (!canFill(container, fluid) || offeredMillibuckets <= 0) {
            return new FillResult(0, container.copy());
        }

        Fluid normalized = FluidCellData.normalizeFluid(fluid);
        FluidCellData.Contents contents = FluidCellData.read(container);
        net.minecraft.nbt.CompoundTag incomingData = fluidData == null
                ? new net.minecraft.nbt.CompoundTag() : fluidData.copy();
        if (!contents.isEmpty() && !contents.fluidData().equals(incomingData)) {
            return new FillResult(0, container.copy());
        }

        long offered = FluidCellMath.toDroplets(offeredMillibuckets);
        long accepted = FluidCellMath.accepted(contents.amountDroplets(), offered);
        int acceptedMillibuckets = FluidCellMath.toMillibuckets(accepted);
        if (acceptedMillibuckets <= 0) return new FillResult(0, container.copy());

        long updated = contents.amountDroplets() + accepted;
        return new FillResult(acceptedMillibuckets,
                FluidCellData.withContents(container, normalized, updated, incomingData));
    }

    public static DrainResult drain(ItemStack container, Fluid requestedFluid, int maxMillibuckets) {
        return drain(container, requestedFluid, null, maxMillibuckets);
    }

    public static DrainResult drain(ItemStack container, Fluid requestedFluid,
            net.minecraft.nbt.CompoundTag requestedData, int maxMillibuckets) {
        if (!FluidCellData.isFluidCell(container) || maxMillibuckets <= 0) {
            return new DrainResult(Fluids.EMPTY, 0, container.copy());
        }

        FluidCellData.Contents contents = FluidCellData.read(container);
        Fluid normalizedRequest = requestedFluid == null ? null : FluidCellData.normalizeFluid(requestedFluid);
        if (contents.isEmpty() || (normalizedRequest != null && normalizedRequest != contents.fluid())
                || (requestedData != null && !contents.fluidData().equals(requestedData))) {
            return new DrainResult(Fluids.EMPTY, 0, container.copy());
        }

        long requested = FluidCellMath.toDroplets(maxMillibuckets);
        long drained = FluidCellMath.drained(contents.amountDroplets(), requested);
        int drainedMillibuckets = FluidCellMath.toMillibuckets(drained);
        if (drainedMillibuckets <= 0) return new DrainResult(Fluids.EMPTY, 0, container.copy());

        long remaining = contents.amountDroplets() - drained;
        ItemStack updated = FluidCellData.withContents(container, contents.fluid(), remaining, contents.fluidData());
        return new DrainResult(contents.fluid(), drainedMillibuckets, updated);
    }
}
