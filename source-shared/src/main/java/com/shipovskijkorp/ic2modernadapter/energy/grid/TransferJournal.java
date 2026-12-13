package com.shipovskijkorp.ic2modernadapter.energy.grid;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.ObjDoubleConsumer;

/** Tick-local traffic belongs to a world session, not to an immutable route description. */
final class TransferJournal<R> {
    private final Map<R, Traffic> traffic = new IdentityHashMap<>();

    private static final class Traffic {
        private long tick = Long.MIN_VALUE;
        private double supplied;
        private double peakPacket;

        void record(long currentTick, double amount, double packet) {
            if (tick != currentTick) {
                tick = currentTick;
                supplied = 0.0;
                peakPacket = 0.0;
            }
            if (amount > 0.0) {
                supplied += amount;
            }
            peakPacket = Math.max(peakPacket, packet);
        }
    }

    void record(long tick, R route, double supplied, double packet) {
        traffic.computeIfAbsent(route, ignored -> new Traffic()).record(tick, supplied, packet);
    }

    double supplied(long tick, R route) {
        Traffic sample = traffic.get(route);
        return sample != null && sample.tick == tick ? sample.supplied : 0.0;
    }

    boolean isEmpty() {
        return traffic.isEmpty();
    }

    void visitPeaks(long tick, ObjDoubleConsumer<R> consumer) {
        // Identity, not value equality: invalidating a route and recomputing it within
        // the same tick must preserve both sets of recorded effects.
        traffic.forEach((route, sample) ->
                consumer.accept(route, sample.tick == tick ? sample.peakPacket : 0.0));
    }

    void clear() {
        traffic.clear();
    }
}
