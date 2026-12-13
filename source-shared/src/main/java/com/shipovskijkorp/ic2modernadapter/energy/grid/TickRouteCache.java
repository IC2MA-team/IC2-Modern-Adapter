package com.shipovskijkorp.ic2modernadapter.energy.grid;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/** Owns the tick-scoped cache independently of route execution and world effects. */
final class TickRouteCache<R> {
    private final Map<Long, List<R>> routes = new HashMap<>();
    private long tick = Long.MIN_VALUE;

    List<R> resolve(long currentTick, long start, long source, Supplier<List<R>> compute) {
        prepare(currentTick);
        // Preserve the existing key calculation and cache behavior in this refactor.
        long key = start * 31L ^ source;
        return routes.computeIfAbsent(key, ignored -> compute.get());
    }

    void prepare(long currentTick) {
        if (tick != currentTick) {
            routes.clear();
            tick = currentTick;
        }
    }

    void invalidate() {
        routes.clear();
    }

    void finishTick(long currentTick) {
        invalidate();
        tick = currentTick + 1L;
    }
}
