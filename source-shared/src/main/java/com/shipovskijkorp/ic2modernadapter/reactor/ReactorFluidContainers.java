package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellHandlerLogic;
import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Plans one container transfer; inventory and tanks are only mutated once the plan fits. */
final class ReactorFluidContainers {
    record Transfer(Ic2FluidKind fluid, int amount, ItemStack container, boolean inPlace) { }

    private ReactorFluidContainers() { }

    static Transfer emptyInto(ItemStack stack, Ic2FluidKind current, int room) {
        if (room <= 0) return null;
        var drain = CannerFluidContainers.drain(stack);
        if (drain == null || !ReactorBlockEntityBase.coldFluid(drain.fluid())
                || (!current.isEmpty() && current != drain.fluid())) return null;
        if (drain.amountMb() <= room) {
            return new Transfer(drain.fluid(), drain.amountMb(), drain.emptyContainer(), false);
        }
        if (stack.getCount() != 1 || !FluidCellData.isFluidCell(stack)) return null;
        var partial = FluidCellHandlerLogic.drain(stack, drain.fluid().nativeFluid(), new CompoundTag(), room);
        return partial.amountMillibuckets() <= 0 ? null
                : new Transfer(drain.fluid(), partial.amountMillibuckets(), partial.container(), true);
    }

    static boolean acceptsHotContainer(ItemStack stack, Ic2FluidKind fluid) {
        if (stack.isEmpty()) return false;
        if ("minecraft:bucket".equals(CannerFluidContainers.itemId(stack))) return true;
        if (!FluidCellData.isFluidCell(stack)) return false;
        var contents = FluidCellData.read(stack);
        if (contents.isEmpty()) return true;
        if (contents.amountMillibuckets() >= FluidCellData.CAPACITY_MILLIBUCKETS || !contents.fluidData().isEmpty()) return false;
        var kind = Ic2FluidKind.fromNative(contents.fluid());
        return (kind == Ic2FluidKind.HOT_COOLANT || kind == Ic2FluidKind.HOT_WATER)
                && (fluid.isEmpty() || fluid == kind);
    }

    static Transfer fillFrom(ItemStack stack, Ic2FluidKind fluid, int available) {
        if (fluid.isEmpty() || !acceptsHotContainer(stack, fluid)) return null;
        var fill = CannerFluidContainers.fill(stack, fluid, available);
        if (fill == null) return null;
        boolean inPlace = FluidCellData.isFluidCell(fill.filledContainer())
                && FluidCellData.read(fill.filledContainer()).amountMillibuckets() < FluidCellData.CAPACITY_MILLIBUCKETS;
        if (inPlace && stack.getCount() != 1) return null;
        return new Transfer(fill.fluid(), fill.amountMb(), fill.filledContainer(), inPlace);
    }
}
