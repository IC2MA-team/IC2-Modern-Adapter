package com.shipovskijkorp.ic2modernadapter.energy.grid;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

/** Coordinates independent routing, telemetry and deferred-effect components per level. */
public final class LevelPowerSession {
    private static final Map<Level, LevelPowerSession> SESSIONS = new WeakHashMap<>();

    public static LevelPowerSession get(Level level) {
        if (level == null) {
            throw new IllegalArgumentException("level");
        }
        synchronized (SESSIONS) {
            return SESSIONS.computeIfAbsent(level, ignored -> new LevelPowerSession());
        }
    }

    private final TickRouteCache<RoutePath> routeCache = new TickRouteCache<>();
    private final CableTelemetry telemetry = new CableTelemetry();
    private final DeferredPowerEffects effects = new DeferredPowerEffects();

    private LevelPowerSession() {
    }

    public List<RoutePath> getOrComputeRoutes(Level level, BlockPos sourcePos, BlockPos startCablePos) {
        return routeCache.resolve(level.getGameTime(), startCablePos.asLong(),
                sourcePos == null ? 0L : sourcePos.asLong(),
                () -> EnergyGridPathFinder.findRoutes(level, sourcePos, startCablePos));
    }

    public void recordPathTransfer(Level level, RoutePath path, double supplied, double packetConducted) {
        if (path == null) {
            return;
        }
        long tick = level.getGameTime();
        routeCache.prepare(tick);
        effects.record(tick, path, supplied, packetConducted);
        for (BlockPos cable : path.cables()) {
            telemetry.recordConduction(cable.asLong(), supplied, packetConducted);
        }
    }

    public void scheduleSinkExplosion(BlockPos sinkPos, double packet) {
        effects.queueSink(sinkPos, packet);
    }

    public CableReadings getNodeStats(BlockPos cablePos) {
        return cablePos == null ? CableReadings.ZERO : telemetry.getPrevious(cablePos.asLong());
    }

    public void invalidateAll() {
        routeCache.invalidate();
    }

    public void invalidateAt(BlockPos ignored) {
        // Preserve tick-scoped invalidation across all loader targets.
        invalidateAll();
    }

    /** Called from the loader-specific end-of-level-tick hook. */
    public void onLevelTickEnd(Level level) {
        if (level == null || level.isClientSide()) {
            return;
        }
        long tick = level.getGameTime();
        effects.flush(level, tick);
        telemetry.endTick();
        routeCache.finishTick(tick);
    }
}
