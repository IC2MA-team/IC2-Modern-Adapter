package com.shipovskijkorp.ic2modernadapter.machine;

/** Owns operation progress and the current upgrade-dependent target duration. */
final class ProcessingClock {
    private int elapsed;
    private int target;

    ProcessingClock(int target) { this.target = target; }
    int elapsed() { return elapsed; }
    int target() { return target; }
    boolean complete() { return elapsed >= target; }
    void clear() { elapsed = 0; }
    void setTarget(int target) { this.target = target; }
    void restoreElapsed(int elapsed) { this.elapsed = Math.max(0, elapsed); }
    void restoreTarget(int target) { this.target = Math.max(1, target); }

    boolean retime(int ticks) {
        if (target == ticks) return false;
        elapsed = ProcessingUpgradeRates.rescaleProgress(elapsed, target, ticks);
        target = ticks;
        return true;
    }

    boolean advance() { return ++elapsed >= target; }

    boolean advance(int ticks) {
        target = ticks;
        return advance();
    }
}
