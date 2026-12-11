package com.shipovskijkorp.ic2modernadapter.fluid;

import net.fabricmc.fabric.api.transfer.v1.client.fluid.FluidVariantRendering;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.world.level.material.Fluid;

/** Resolves the color registered by another Fabric mod for its fluid variant. */
public final class PlatformFluidColor {
    private PlatformFluidColor() {}

    public static int color(Fluid fluid) {
        return FluidVariantRendering.getColor(FluidVariant.of(fluid)) & 0xFFFFFF;
    }
}
