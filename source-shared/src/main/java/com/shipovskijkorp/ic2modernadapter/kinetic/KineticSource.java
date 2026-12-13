package com.shipovskijkorp.ic2modernadapter.kinetic;

import net.minecraft.core.Direction;

/** Directional mechanical energy endpoint. KU are integral, and simulation never spends them. */
public interface KineticSource {
    int kineticBandwidth(Direction side);
    int drawKinetic(Direction side, int requested, boolean simulate);
}
