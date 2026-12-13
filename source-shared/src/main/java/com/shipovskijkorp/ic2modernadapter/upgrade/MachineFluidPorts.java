package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir;
import java.util.List;
import net.minecraft.world.level.material.Fluid;

/** Separate input and output reservoirs for machines which have more than one tank. */
public interface MachineFluidPorts {
    List<FluidReservoir> fluidPorts();
    default void recoverOutput(Fluid fluid, int amount) { }
}
