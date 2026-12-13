package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.client.extensions.common.IClientFluidTypeExtensions;
import net.minecraftforge.fluids.FluidStack;

/** Resolves the tint supplied by another Forge mod's FluidType. */
public final class PlatformFluidColor {
    private PlatformFluidColor() {}

    public static int color(Fluid fluid) {
        return IClientFluidTypeExtensions.of(fluid).getTintColor(new FluidStack(fluid, 1_000)) & 0xFFFFFF;
    }
}
