package com.shipovskijkorp.ic2modernadapter.boat;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;

/** Platform-selected boat implementation, with unchanged entity registry identities. */
public final class PlatformIndustrialBoat extends IndustrialBoat {
    public PlatformIndustrialBoat(EntityType<? extends Boat> type, Level level, BoatKind kind) {
        super(type, level, kind);
    }
}
