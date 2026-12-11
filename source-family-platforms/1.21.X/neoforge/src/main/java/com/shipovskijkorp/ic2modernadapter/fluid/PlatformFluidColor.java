package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;

/** Resolves the tint supplied by another NeoForge mod's FluidType. */
public final class PlatformFluidColor {
    private PlatformFluidColor() {}

    public static int color(Fluid fluid) {
        return IClientFluidTypeExtensions.of(fluid).getTintColor(new FluidStack(fluid, 1_000)) & 0xFFFFFF;
    }
}
