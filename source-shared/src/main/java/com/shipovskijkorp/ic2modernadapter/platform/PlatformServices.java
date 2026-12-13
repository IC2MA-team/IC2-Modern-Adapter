package com.shipovskijkorp.ic2modernadapter.platform;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.platform.storage.FluidStorage;
import com.shipovskijkorp.ic2modernadapter.platform.storage.ItemStorage;
import com.shipovskijkorp.ic2modernadapter.platform.storage.PlatformStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Internal platform facade; fresh sided lookups, no native capability types in callers. */
public final class PlatformServices {
    private PlatformServices() {}
    public static ItemStorage items(Level level, BlockPos pos, Direction side) { return PlatformStorage.items(level, pos, side); }
    public static FluidStorage fluids(Level level, BlockPos pos, Direction side) { return PlatformStorage.fluids(level, pos, side); }
    public static IEuEnergyStorage eu(BlockEntity entity) { return entity instanceof IEuEnergyStorage endpoint ? endpoint : null; }
    public static IEuEnergyStorage eu(Level level, BlockPos pos) { return level == null || pos == null ? null : eu(level.getBlockEntity(pos)); }
}
