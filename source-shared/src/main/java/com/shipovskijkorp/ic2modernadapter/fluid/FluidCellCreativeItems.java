package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Additional creative variants for fluids registered by other mods, matching IC2's dynamic tab. */
public final class FluidCellCreativeItems {
    private FluidCellCreativeItems() {}

    public static List<ItemStack> additionalStacks() {
        List<ItemStack> result = new ArrayList<>();
        Set<ResourceLocation> seen = new HashSet<>();
        for (Fluid registered : BuiltInRegistries.FLUID) {
            Fluid fluid = FluidCellData.normalizeFluid(registered);
            if (fluid == null || fluid == Fluids.EMPTY) continue;
            ResourceLocation id = FluidCellData.fluidId(fluid);
            if (id == null || "ic2ma".equals(id.getNamespace()) || !seen.add(id)) continue;
            result.add(FluidCellData.withContents(IC2Stacks.create("empty_fluid_cell"),
                    fluid, FluidCellData.CAPACITY_DROPLETS));
        }
        return result;
    }
}
