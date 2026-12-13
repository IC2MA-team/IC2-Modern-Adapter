package com.shipovskijkorp.ic2modernadapter.energy.grid;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

/** Immutable best-loss route from a starting cable to an EU sink. */
public final class RoutePath {
    private final BlockPos sinkPos;
    private final Direction intoSink;
    private final double loss;
    private final List<BlockPos> cables;
    final double minEffectEnergy;

    RoutePath(
            BlockPos sinkPos,
            Direction intoSink,
            double loss,
            List<BlockPos> cables,
            double minConductorBreakdownEnergy,
            double minInsulationBreakdownEnergy,
            double minInsulationEnergyAbsorption) {
        this.sinkPos = sinkPos.immutable();
        this.intoSink = intoSink;
        this.loss = loss;
        this.cables = List.copyOf(cables);
        this.minEffectEnergy = Math.min(
                minConductorBreakdownEnergy,
                Math.min(minInsulationBreakdownEnergy, minInsulationEnergyAbsorption));
    }

    public BlockPos sinkPos() {
        return sinkPos;
    }

    public Direction intoSink() {
        return intoSink;
    }

    public double loss() {
        return loss;
    }

    public List<BlockPos> cables() {
        return cables;
    }

}
