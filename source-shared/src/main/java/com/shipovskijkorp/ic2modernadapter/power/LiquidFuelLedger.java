package com.shipovskijkorp.ic2modernadapter.power;

/** Pending EU from fuel already consumed by a semifluid generator. */
final class LiquidFuelLedger {
    private int pending;
    private int rate = 32;

    int pending() { return pending; }
    int rate() { return rate; }

    void restore(int eu, int outputRate) {
        pending = Math.max(0, Math.min(256, eu));
        rate = outputRate == 8 || outputRate == 16 || outputRate == 32 ? outputRate : 32;
    }

    /** Plan a refill without mixing pending energy from fuels at different rates. */
    int planRefill(int available, int perMb, int nextRate, long room) {
        if (pending >= rate || available <= 0 || (pending != 0 && rate != nextRate) || room < nextRate) return 0;
        int needed = Math.max(1, (nextRate + perMb - 1) / perMb);
        return Math.min(needed, available);
    }

    void recordFuel(int amount, int perMb, int nextRate) {
        pending += amount * perMb;
        rate = nextRate;
    }

    int produce(long room) {
        if (pending <= 0 || room < rate) return 0;
        int made = Math.min(rate, pending);
        pending -= made;
        return made;
    }
}
