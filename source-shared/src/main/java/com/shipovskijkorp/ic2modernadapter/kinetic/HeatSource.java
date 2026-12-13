package com.shipovskijkorp.ic2modernadapter.kinetic;

import net.minecraft.core.Direction;

/** Minimal HU output contract used by the kinetic Stirling and steam boiler. */
public interface HeatSource {
    int drawHeat(Direction side, int requested, boolean simulate);
}
