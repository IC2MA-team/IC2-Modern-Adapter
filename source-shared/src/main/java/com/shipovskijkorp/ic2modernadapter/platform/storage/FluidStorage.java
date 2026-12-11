package com.shipovskijkorp.ic2modernadapter.platform.storage;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.world.level.material.Fluid;

/** A sided fluid endpoint, with amounts expressed in whole millibuckets.
 * Implementations preserve the native stack/variant during a move. Simulation never commits.
 * A recovery callback is optional for special output-only owned tanks; native transactional
 * backends do not need it. Capability backends can only compensate best-effort if an external
 * handler violates its simulated acceptance. */
public interface FluidStorage {
    /** Insert newly produced, untagged fluid; simulation does not modify the endpoint. */
    default int insert(Fluid fluid, int maxMb, boolean simulate) {return 0;}
    /** Insert a fluid variant while preserving its optional legacy NBT payload. */
    default int insert(Fluid fluid, net.minecraft.nbt.CompoundTag data, int maxMb, boolean simulate) {
        return insert(fluid, maxMb, simulate);
    }
    int moveTo(FluidStorage destination, Predicate<Fluid> allowed, int maxMb, boolean simulate,
               BiConsumer<Fluid, Integer> recoverOutput);
    default int moveTo(FluidStorage destination, Predicate<Fluid> allowed, int maxMb, boolean simulate) {
        return moveTo(destination, allowed, maxMb, simulate, null);
    }
}
