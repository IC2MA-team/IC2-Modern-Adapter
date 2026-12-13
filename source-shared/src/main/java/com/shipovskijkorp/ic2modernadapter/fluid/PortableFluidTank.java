package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge;
import com.shipovskijkorp.ic2modernadapter.content.item.FoamRules;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Fluid API view of fixed-fluid portable equipment; never changes the item identity. */
public final class PortableFluidTank {
    private PortableFluidTank() {}
    public static boolean isTank(ItemStack stack) { return JetpackFuel.isPack(stack) || FoamCharge.isTank(stack); }
    public static int capacity(ItemStack stack) { return FoamCharge.isTank(stack) ? FoamCharge.capacity(stack) : JetpackFuel.CAPACITY; }
    public static int stored(ItemStack stack) { return FoamCharge.isTank(stack) ? FoamCharge.get(stack) : JetpackFuel.stored(stack); }
    public static Fluid fluid(ItemStack stack) {
        return FoamCharge.isTank(stack) ? BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse("ic2ma:construction_foam")).orElse(Fluids.EMPTY) : JetpackFuel.fluid();
    }
    public static boolean accepts(ItemStack stack, Fluid fluid) {
        return isTank(stack) && fluid != null && fluid != Fluids.EMPTY && fluid(stack) == FluidCellData.normalizeFluid(fluid);
    }
    public static void set(ItemStack stack, int amount) {
        if (FoamCharge.isTank(stack)) FoamCharge.set(stack, amount); else if (JetpackFuel.isPack(stack)) JetpackFuel.set(stack, amount);
    }
    public static ItemStack copyWithFuel(ItemStack stack, int amount) { ItemStack copy = stack.copyWithCount(1); set(copy, amount); return copy; }
    public static int fill(ItemStack stack, Fluid fluid, int amount, boolean simulate) {
        if (stack.getCount() != 1 || !accepts(stack, fluid)) return 0;
        int old = stored(stack), accepted = FoamRules.accepted(old, capacity(stack), amount);
        if (!simulate && accepted > 0) set(stack, old + accepted);
        return accepted;
    }
    public static int drain(ItemStack stack, int amount, boolean simulate) {
        if (!isTank(stack) || stack.getCount() != 1) return 0;
        int old = stored(stack), drained = Math.min(old, Math.max(0, amount));
        if (!simulate && drained > 0) set(stack, old - drained);
        return drained;
    }
}
