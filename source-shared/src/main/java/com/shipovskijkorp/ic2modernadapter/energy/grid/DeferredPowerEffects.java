package com.shipovskijkorp.ic2modernadapter.energy.grid;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

/** Collects and applies deferred electrical world effects at the end of a server tick. */
final class DeferredPowerEffects {
    private final TransferJournal<RoutePath> traffic = new TransferJournal<>();
    private final Map<Long, Double> sinkOverloads = new HashMap<>();

    void record(long tick, RoutePath route, double supplied, double packet) {
        traffic.record(tick, route, supplied, packet);
    }

    void queueSink(BlockPos pos, double packet) {
        if (pos == null || packet <= 0.0) {
            return;
        }
        sinkOverloads.merge(pos.asLong(), packet, Math::max);
    }

    void flush(Level level, long tick) {
        if (!traffic.isEmpty()) {
            IdentityHashMap<LivingEntity, Double> shockEnergy = new IdentityHashMap<>();
            traffic.visitPeaks(tick, (route, packet) -> {
                if (packet > 0.0 && packet > route.minEffectEnergy) {
                    OverVoltageProcessor.applyCableEffects(level, route.cables(), packet, shockEnergy);
                }
            });
            OverVoltageProcessor.applyAccumulatedShockDamage(level, shockEnergy);
            traffic.clear();
        }

        if (!sinkOverloads.isEmpty()) {
            sinkOverloads.forEach((pos, packet) ->
                    OverVoltageProcessor.explodeSink(level, BlockPos.of(pos), packet));
            sinkOverloads.clear();
        }
    }
}
