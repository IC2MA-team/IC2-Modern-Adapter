package com.shipovskijkorp.ic2modernadapter.energy.cable;

/** Volatile output of a detector; the active model is a separate block state. */
final class DetectorCableSignal {
    private static final int SAMPLE_INTERVAL = 32;
    private static final int MAX_SIGNAL = 15;

    private int ticks;
    private int redstone;
    private int comparator;

    boolean advance() {
        if (++ticks < SAMPLE_INTERVAL) {
            return false;
        }
        ticks = 0;
        return true;
    }

    void sample(double energyIn) {
        redstone = energyIn > 0.0D ? MAX_SIGNAL : 0;
        double normalized = energyIn / EuCableVariant.DETECTOR_0.capacity();
        comparator = (int) (Math.min(1.0D, Math.max(0.0D, normalized)) * MAX_SIGNAL);
    }

    int redstone() { return redstone; }

    int comparator() { return comparator; }
}
