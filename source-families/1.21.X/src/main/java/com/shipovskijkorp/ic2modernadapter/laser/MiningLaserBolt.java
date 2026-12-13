package com.shipovskijkorp.ic2modernadapter.laser;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;

/** Family-specific entity data initialization. Shot state is transient and server-only. */
public final class MiningLaserBolt extends LaserBoltBase {
    public MiningLaserBolt(EntityType<? extends MiningLaserBolt> type, Level level) { super(type, level); }
    @Override protected void defineSynchedData(net.minecraft.network.syncher.SynchedEntityData.Builder builder) { }
}
