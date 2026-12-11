package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Numeric item-model predicate selecting the original still-texture overlay for partial cells. */
public final class FluidCellModelPredicate {
    private FluidCellModelPredicate() {}

    public static float value(ItemStack stack) {
        FluidCellData.Contents contents = FluidCellData.read(stack);
        if (contents.isEmpty()) return 0.0F;
        ResourceLocation id = FluidCellData.fluidId(contents.fluid());
        if (id == null) return 0.0F;
        if ("minecraft".equals(id.getNamespace())) {
            if ("water".equals(id.getPath())) return 19.0F / 32.0F;
            if ("lava".equals(id.getPath())) return 20.0F / 32.0F;
            return 0.0F;
        }
        if (!"ic2ma".equals(id.getNamespace())) return 0.0F;

        Ic2FluidSpec[] fluids = Ic2FluidSpec.values();
        for (int index = 0; index < fluids.length; index++) {
            if (fluids[index].path().equals(id.getPath())) return (index + 1.0F) / 32.0F;
        }
        return 0.0F;
    }
}
