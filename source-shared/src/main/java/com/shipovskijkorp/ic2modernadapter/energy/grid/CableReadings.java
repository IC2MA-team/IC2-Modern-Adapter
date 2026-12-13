package com.shipovskijkorp.ic2modernadapter.energy.grid;

/** Immutable previous-tick EU readings for a cable position. */
public record CableReadings(double energyIn, double energyOut, int voltageTier) {
    public static final CableReadings ZERO = new CableReadings(0.0, 0.0, 0);
}
