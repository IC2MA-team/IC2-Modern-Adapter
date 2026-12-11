package com.shipovskijkorp.ic2modernadapter.fluid;

import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.material.Fluid;

/** Stores legacy FluidStack NBT in the modern fluid variant's custom-data component. */
public final class PlatformFluidVariantData {
    private PlatformFluidVariantData() {}

    public static boolean supported(FluidVariant variant) {
        return variant.getComponents().equals(create(variant.getFluid(), data(variant)).getComponents());
    }

    public static CompoundTag data(FluidVariant variant) {
        CustomData data = variant.getComponentMap().get(DataComponents.CUSTOM_DATA);
        return data == null ? new CompoundTag() : data.copyTag();
    }

    public static FluidVariant create(Fluid fluid, CompoundTag data) {
        if (data == null || data.isEmpty()) return FluidVariant.of(fluid);
        DataComponentPatch patch = DataComponentPatch.builder()
                .set(DataComponents.CUSTOM_DATA, CustomData.of(data.copy()))
                .build();
        return FluidVariant.of(fluid, patch);
    }
}
