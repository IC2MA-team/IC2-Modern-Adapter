package com.shipovskijkorp.ic2modernadapter.boat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidType;

/** Platform-selected boat implementation, with unchanged entity registry identities. */
public final class PlatformIndustrialBoat extends IndustrialBoat {
    public PlatformIndustrialBoat(EntityType<? extends Boat> type, Level level, BoatKind kind) {
        super(type, level, kind);
    }

    // Preserve native modded-fluid support; only extend it for the electric boat.
    @Override
    public boolean canBoatInFluid(FluidState state) {
        return kind() == BoatKind.ELECTRIC && state.is(FluidTags.LAVA)
                || super.canBoatInFluid(state);
    }

    @Override
    public boolean canBoatInFluid(FluidType type) {
        return kind() == BoatKind.ELECTRIC && type == Fluids.LAVA.getFluidType()
                || super.canBoatInFluid(type);
    }
}
