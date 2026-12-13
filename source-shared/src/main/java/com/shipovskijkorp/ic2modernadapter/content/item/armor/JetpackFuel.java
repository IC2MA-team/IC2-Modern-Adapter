package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Dedicated 30-bucket tank. A pack is not a fluid cell and never changes registry identity. */
public final class JetpackFuel {
    public static final int CAPACITY = JetpackRules.CAPACITY;
    private static final ResourceLocation BIOGAS_ID = ResourceLocation.tryParse("ic2ma:biogas");
    private JetpackFuel() {}
    public static boolean isPack(ItemStack stack) { return stack != null && !stack.isEmpty() && stack.getItem() instanceof FluidJetpackItem; }
    public static Fluid fluid() { return BuiltInRegistries.FLUID.getOptional(BIOGAS_ID).orElse(Fluids.EMPTY); }
    public static boolean accepts(Fluid fluid) {
        return fluid != null && fluid != Fluids.EMPTY && BIOGAS_ID.equals(FluidCellData.fluidId(fluid));
    }
    public static int stored(ItemStack stack) {
        if (!isPack(stack)) return 0;
        CompoundTag tank = IC2Stacks.electricData(stack).getCompound("Fluid");
        String id = tank.getString("FluidName");
        if (!id.equals("ic2ma:biogas") && !id.equals("ic2:biogas") && !id.equals("ic2biogas") && !id.equals("biogas")) return 0;
        return JetpackRules.clampFuel(tank.getInt("Amount"));
    }
    public static void set(ItemStack stack, int amount) {
        if (!isPack(stack)) return;
        CompoundTag data = IC2Stacks.electricData(stack);
        amount = JetpackRules.clampFuel(amount);
        if (amount == 0) data.remove("Fluid");
        else {
            CompoundTag tank = new CompoundTag();
            tank.putString("FluidName", BIOGAS_ID.toString()); tank.putInt("Amount", amount);
            data.put("Fluid", tank);
        }
        IC2Stacks.setElectricData(stack, data);
    }
    public static ItemStack copyWithFuel(ItemStack stack, int amount) {
        ItemStack copy = stack.copyWithCount(1); set(copy, amount); return copy;
    }
    public static int fill(ItemStack stack, Fluid fluid, int amount, boolean simulate) {
        if (!isPack(stack) || stack.getCount() != 1 || !accepts(fluid)) return 0;
        int old = stored(stack), accepted = JetpackRules.accepted(old, amount);
        if (!simulate && accepted > 0) set(stack, old + accepted);
        return accepted;
    }
    public static int drain(ItemStack stack, int amount, boolean simulate) {
        if (!isPack(stack) || stack.getCount() != 1) return 0;
        int old = stored(stack), drained = JetpackRules.drained(old, amount);
        if (!simulate && drained > 0) set(stack, old - drained);
        return drained;
    }
    public static int legacyDamage(ItemStack stack) {
        return JetpackRules.recipeDamage(stored(stack));
    }
}
