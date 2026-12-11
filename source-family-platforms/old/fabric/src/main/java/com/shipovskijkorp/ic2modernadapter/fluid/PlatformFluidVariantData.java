package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;

/** FluidVariant NBT bridge for the 1.20.1 Transfer API. */
public final class PlatformFluidVariantData {
    private PlatformFluidVariantData() {}

    public static boolean supported(FluidVariant variant) { return true; }

    public static CompoundTag data(FluidVariant variant) {
        return variant.hasNbt() ? variant.getNbt().copy() : new CompoundTag();
    }

    public static FluidVariant create(Fluid fluid, CompoundTag data) {
        return data == null || data.isEmpty() ? FluidVariant.of(fluid) : FluidVariant.of(fluid, data.copy());
    }
}
