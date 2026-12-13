package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Tint for the dynamic fluid-cell window model. */
public final class FluidCellColors {
    public static int color(ItemStack stack, int tintIndex) {
        if (tintIndex != 1) return -1;
        FluidCellData.Contents contents = FluidCellData.read(stack);
        if (contents.isEmpty()) return -1;
        Fluid fluid = contents.fluid();
        if (fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) return 0xFF3F76E4;
        if (fluid == Fluids.LAVA || fluid == Fluids.FLOWING_LAVA) return 0xFFFF6A00;
        var id = FluidCellData.fluidId(fluid);
        if (id != null && id.getNamespace().equals("ic2ma")) {
            var spec = Ic2FluidSpec.find(id.getPath());
            if (spec != null) return -1; // IC2 overlays already carry their original colors.
        }
        return 0xFF000000 | (PlatformFluidColor.color(fluid) & 0xFFFFFF);
    }

    private FluidCellColors() {}
}
