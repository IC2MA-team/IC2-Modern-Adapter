package com.shipovskijkorp.ic2modernadapter.energy.grid;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

/** Dependency-free checks for the routing-cache, transfer-journal and cable-telemetry contracts. */
public final class PowerSessionChecks {
    private static int checks;

    private static void require(String label, boolean condition) {
        if (!condition) throw new AssertionError(label);
        checks++;
    }

    private static void cacheLifetime() {
        TickRouteCache<String> cache = new TickRouteCache<>();
        AtomicInteger computations = new AtomicInteger();
        Supplier<List<String>> compute = () -> List.of("route-" + computations.incrementAndGet());
        List<String> first = cache.resolve(17, 100, 8, compute);
        require("same route and tick reuse the cached list", first == cache.resolve(17, 100, 8, compute));
        require("other sources get their own routes", first != cache.resolve(17, 100, 9, compute));
        require("other starting cables get their own routes", first != cache.resolve(17, 101, 8, compute));
        require("exactly three route calculations", computations.get() == 3);
        cache.invalidate();
        List<String> refreshed = cache.resolve(17, 100, 8, compute);
        require("topology invalidation discards same-tick routes", refreshed != first);
        cache.prepare(17);
        require("recording traffic in the same tick does not discard routes", refreshed == cache.resolve(17, 100, 8, compute));
        List<String> next = cache.resolve(18, 100, 8, compute);
        require("tick change discards previous routes", next != refreshed);
        cache.finishTick(18);
        require("end-of-tick clears routes", next != cache.resolve(19, 100, 8, compute));
        List<String> skipped = cache.resolve(25, 100, 8, compute);
        require("time jumps invalidate the cache", skipped != next && computations.get() == 7);
        require("empty route results are cached", cache.resolve(25, 10, 0, List::of).isEmpty());
        require("empty route results do not trigger repeated searches", cache.resolve(25, 10, 0, () -> { throw new AssertionError("recomputed empty result"); }).isEmpty());
    }

    private static void trafficJournal() {
        TransferJournal<String> journal = new TransferJournal<>();
        String first = new String("same topology");
        String recomputed = new String("same topology");
        require("journal initially empty", journal.isEmpty());
        journal.record(40, first, 16, 32);
        journal.record(40, first, 8, 24);
        journal.record(40, first, 0, 64);
        journal.record(40, first, -9, 0);
        journal.record(40, recomputed, 4, 128);
        Map<String, Double> peaks = new IdentityHashMap<>();
        journal.visitPeaks(40, peaks::put);
        require("route identity survives same-tick topology recalculation", peaks.size() == 2);
        require("highest packet wins rather than packet sum", peaks.get(first) == 64.0);
        require("independent recomputed route peak", peaks.get(recomputed) == 128.0);
        require("positive supplied energy is accumulated", journal.supplied(40, first) == 24.0);
        require("different routes have independent supplied energy", journal.supplied(40, recomputed) == 4.0);
        journal.record(41, first, 3, 5);
        peaks.clear();
        journal.visitPeaks(41, peaks::put);
        require("later tick resets route peak", peaks.get(first) == 5.0);
        require("later tick resets route energy", journal.supplied(41, first) == 3.0);
        require("unrefreshed route does not emit stale effects", peaks.get(recomputed) == 0.0 && journal.supplied(41, recomputed) == 0.0);
        journal.clear();
        require("journal can be drained after effects", journal.isEmpty());
        List<Double> drained = new ArrayList<>();
        journal.visitPeaks(41, (route, packet) -> drained.add(packet));
        require("cleared routes never emit effects", drained.isEmpty());
    }

    private static void telemetryLifetime() {
        CableTelemetry telemetry = new CableTelemetry();
        require("unknown cable starts at zero", telemetry.getPrevious(5).equals(CableReadings.ZERO));
        telemetry.recordConduction(5, 24, 32);
        telemetry.recordConduction(5, 8, 128);
        telemetry.recordConduction(5, 0, 512);
        telemetry.recordConduction(7, 0, 32);
        telemetry.recordConduction(9, -1, 0);
        require("readings are not published mid-tick", telemetry.getPrevious(5).equals(CableReadings.ZERO));
        telemetry.endTick();
        require("current energy and maximum voltage are published", telemetry.getPrevious(5).equals(new CableReadings(32, 32, 3)));
        require("zero delivered EU still records conducted voltage", telemetry.getPrevious(7).equals(new CableReadings(0, 0, 1)));
        require("nonpositive inputs do not create readings", telemetry.getPrevious(9).equals(CableReadings.ZERO));
        telemetry.recordConduction(5, 6, 8);
        require("published readings remain stable during next tick", telemetry.getPrevious(5).equals(new CableReadings(32, 32, 3)));
        telemetry.endTick();
        require("next tick starts with independent totals", telemetry.getPrevious(5).equals(new CableReadings(6, 6, 0)));
        require("inactive cables disappear from published readings", telemetry.getPrevious(7).equals(CableReadings.ZERO));
        telemetry.endTick();
        require("idle tick publishes no stale energy", telemetry.getPrevious(5).equals(CableReadings.ZERO));
    }

    public static void main(String[] args) {
        checks = 0;
        cacheLifetime();
        trafficJournal();
        telemetryLifetime();
        System.out.println("Power session contract checks passed: " + checks);
    }
}
