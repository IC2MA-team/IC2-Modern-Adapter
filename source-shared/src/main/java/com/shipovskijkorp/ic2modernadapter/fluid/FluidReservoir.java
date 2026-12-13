package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.material.Fluid;

/** Transactional view of a single fluid tank. */
public interface FluidReservoir {
    record Snapshot(Fluid fluid, CompoundTag variant, int amount) { }
    Fluid fluid();
    CompoundTag variant();
    int amount();
    int fluidCapacity();
    boolean isRemoved();
    int fill(Fluid incoming, CompoundTag data, int requested, boolean simulate);
    int drain(Fluid requested, CompoundTag data, int max, boolean simulate);
    Snapshot snapshot();
    void restore(Snapshot snapshot);
    void fluidChanged();
}
