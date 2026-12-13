package com.shipovskijkorp.ic2modernadapter.power;

/** Owns the stored conversion time and the passive sub-EU accumulator, not the world or inventory. */
final class WaterMillFuelState {
    private int remainingTicks;
    private int outputRate;
    private int microStorage;

    int remainingTicks() { return remainingTicks; }
    int outputRate() { return outputRate; }
    boolean hasFuel() { return WaterMillLogic.canConvert(remainingTicks); }
    boolean canAcceptContainer() { return WaterMillLogic.canAcceptContainer(remainingTicks); }

    boolean acceptContainer(int stackSize, boolean returnsContainer) {
        if (!WaterMillLogic.canConsumeContainer(remainingTicks, stackSize, returnsContainer)) return false;
        remainingTicks += WaterMillLogic.CONTAINER_FUEL;
        outputRate = WaterMillLogic.containerOutputRate(returnsContainer);
        return true;
    }

    void accumulatePassive(int waterBlocks) {
        WaterMillLogic.PassiveOutput flow = WaterMillLogic.accumulate(waterBlocks, microStorage);
        microStorage = flow.microStorage();
        if (flow.energy() > 0) {
            remainingTicks++;
            outputRate = flow.energy();
        }
    }

    int convertTick() {
        if (!hasFuel()) return 0;
        remainingTicks--;
        return outputRate;
    }

    /** The passive accumulator was transient before this change and stays transient. */
    void restoreFuel(int ticks, int rate) {
        remainingTicks = Math.max(0, Math.min(WaterMillLogic.FUEL_CAPACITY, ticks));
        outputRate = Math.max(1, Math.min(2, rate));
    }
}
