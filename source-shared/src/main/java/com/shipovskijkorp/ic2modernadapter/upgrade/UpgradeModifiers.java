package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.machine.ProcessingUpgradeRates;

/** A per-scan accumulator of installed processing modifiers, separate from slot and transfer access. */
public final class UpgradeModifiers {
    private int speed, transformer, storage;

    public static boolean affectsRates(UpgradeKind kind) {
        return kind == UpgradeKind.OVERCLOCKER || kind == UpgradeKind.TRANSFORMER || kind == UpgradeKind.ENERGY_STORAGE;
    }

    public void add(UpgradeKind kind, int count) {
        switch (kind) {
            case OVERCLOCKER -> speed += count;
            case TRANSFORMER -> transformer += count;
            case ENERGY_STORAGE -> storage += count;
            default -> { }
        }
    }

    public ProcessingUpgradeRates rates(int ticks, long demand, long capacity, int tier) {
        return ProcessingUpgradeRates.calculate(ticks, (int) demand, (int) capacity, tier, speed, transformer, storage);
    }
}
