package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageBounds;

/** Stored EU is independent of the current upgrade-dependent capacity. */
final class MachineEnergyBuffer {
    private long stored;

    long stored() { return stored; }

    void restore(long value) { stored = Math.max(0L, value); }

    long free(long capacity) { return EuStorageBounds.free(stored, capacity); }

    long accept(long amount, long capacity, boolean simulate) {
        long accepted = EuStorageBounds.accept(stored, capacity, amount);
        if (!simulate && accepted > 0) stored += accepted;
        return accepted;
    }

    // The discharge adapter has already reserved this amount against the current capacity.
    void credit(long accepted) { stored += accepted; }

    boolean consume(long amount) {
        if (amount <= 0L) return true;
        if (stored < amount) return false;
        stored -= amount;
        return true;
    }
}
