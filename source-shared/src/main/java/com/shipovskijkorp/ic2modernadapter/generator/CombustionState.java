package com.shipovskijkorp.ic2modernadapter.generator;

/** Fuel lifetime, stored EU and charging debits for the solid-fuel generator. */
final class CombustionState {
    private long stored;
    private int remaining;
    private int initial;

    long stored() { return stored; }
    int remaining() { return remaining; }
    int initial() { return initial; }
    long free() { return Math.max(0L, GeneratorConstants.CAPACITY_EU - stored); }
    void restoreEnergy(long value) { stored = Math.max(0L, Math.min(GeneratorConstants.CAPACITY_EU, value)); }
    void restoreRemaining(int value) { remaining = Math.max(0, value); }
    void restoreInitial(int value) { initial = Math.max(0, value); }

    boolean needsFuel(long production) {
        return remaining <= 0 && production > 0 && free() >= production;
    }

    void ignite(int ticks) {
        remaining += ticks;
        initial = ticks;
    }

    /** Already loaded fuel burns even when the EU buffer is full. */
    boolean advance(long production) {
        if (remaining <= 0 || production <= 0L) return false;
        stored = Math.min(GeneratorConstants.CAPACITY_EU, stored + production);
        remaining--;
        return true;
    }

    void debitCharge(long accepted) {
        stored = Math.max(0L, stored - Math.min(stored, accepted));
    }

    long extract(long amount, long packetLimit, boolean simulate) {
        if (amount <= 0L || stored <= 0L) return 0L;
        long extracted = Math.min(Math.min(amount, packetLimit), stored);
        if (!simulate) stored -= extracted;
        return extracted;
    }

    double fuelRatio() {
        return remaining <= 0 || initial <= 0 ? 0.0 : (double) remaining / (double) initial;
    }
}
