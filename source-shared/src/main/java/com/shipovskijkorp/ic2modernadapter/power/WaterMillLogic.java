package com.shipovskijkorp.ic2modernadapter.power;

/** Loader-neutral rules mirrored from IC2 2.8.222's electric Water Mill. */
public final class WaterMillLogic {
    public static final int FUEL_CAPACITY = 2000;
    public static final int CONTAINER_FUEL = 500;
    public static final int MICRO_EU_PER_EU = 100;

    public record PassiveOutput(int energy, int microStorage) {}

    public static boolean canAcceptContainer(int fuelTicks) {
        return fuelTicks >= 0 && fuelTicks + CONTAINER_FUEL <= FUEL_CAPACITY;
    }

    /** IC2's classic water_cell is consumed; fluid cells and buckets return an empty container. */
    public static boolean returnsContainer(String itemPath, boolean hasReturnedContainer) {
        return hasReturnedContainer && !"water_cell".equals(itemPath);
    }

    /** InvSlotConsumable refuses stacked items when their item type has a container item. */
    public static boolean canConsumeContainer(int fuelTicks, int stackSize, boolean returnsContainer) {
        return stackSize > 0 && canAcceptContainer(fuelTicks) && (!returnsContainer || stackSize == 1);
    }

    /** IC2 uses hasContainerItem on the filled item, not on the drained remainder. */
    public static int containerOutputRate(boolean returnsContainer) {
        return returnsContainer ? 1 : 2;
    }

    /** Each adjacent water block contributes one micro-EU per tick at the default balance factor. */
    public static PassiveOutput accumulate(int waterBlocks, int microStorage) {
        int total = Math.max(0, microStorage) + Math.max(0, waterBlocks);
        int energy = total / MICRO_EU_PER_EU;
        return new PassiveOutput(energy, total - energy * MICRO_EU_PER_EU);
    }

    /** IC2's Water Mill overrides isConverting() and converts whenever stored fuel is positive. */
    public static boolean canConvert(int fuelTicks) {
        return fuelTicks > 0;
    }

    /** The original bucket gauge displays remaining fuel ticks, not nearby water. */
    public static double fuelRatio(int fuelTicks) {
        return Math.max(0, Math.min(FUEL_CAPACITY, fuelTicks)) / (double) FUEL_CAPACITY;
    }

    /** The original rotor runs at full speed on stored fuel and scales with local water otherwise. */
    public static float rotorSpeed(int fuelTicks, int waterBlocks) {
        return fuelTicks > 0 ? 1.0F : Math.max(0, waterBlocks) / 25.0F;
    }

    private WaterMillLogic() {}
}
