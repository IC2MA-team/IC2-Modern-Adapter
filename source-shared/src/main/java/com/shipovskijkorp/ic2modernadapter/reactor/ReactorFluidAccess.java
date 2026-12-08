package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Maps loader fluid interfaces to the shared millibucket tanks. */
public final class ReactorFluidAccess {
    public static ReactorBlockEntityBase resolve(BlockEntity entity) {
        if (entity instanceof ReactorBlockEntityBase core) return core;
        if (entity instanceof ReactorPartBlockEntity part) return part.fluidReactor();
        return null;
    }
    public static Fluid fluid(Ic2FluidKind kind) {
        return switch (kind) {
            case WATER -> Fluids.WATER;
            case COOLANT, HOT_COOLANT, HOT_WATER -> IC2ContentRegistries.fluid(kind.key()).get();
            default -> Fluids.EMPTY;
        };
    }
    public static Ic2FluidKind kind(Fluid fluid) {
        for (Ic2FluidKind kind : new Ic2FluidKind[]{Ic2FluidKind.WATER,Ic2FluidKind.COOLANT,Ic2FluidKind.HOT_COOLANT,Ic2FluidKind.HOT_WATER})
            if (fluid == fluid(kind)) return kind;
        return Ic2FluidKind.EMPTY;
    }
    private ReactorFluidAccess() {}
}
