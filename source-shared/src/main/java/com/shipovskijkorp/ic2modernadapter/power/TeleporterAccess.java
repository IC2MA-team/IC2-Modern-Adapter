package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

/** Resolve a previously selected destination on demand, even outside player view distance. */
public final class TeleporterAccess {
    private TeleporterAccess() {}

    public static boolean isTeleporter(BlockState state) {
        return PowerUnitSpec.TELEPORTER.id.equals(MachineFacingBlock.path(state));
    }

    public static boolean validPosition(ServerLevel level, BlockPos pos) {
        return !level.isOutsideBuildHeight(pos) && level.getWorldBorder().isWithinBounds(pos);
    }

    public static PowerUnitBlockEntityBase resolve(ServerLevel level, BlockPos pos) {
        if (!validPosition(level, pos)) return null;
        // A genuine link must not depend on the receiving chunk being within simulation distance.
        if (!level.hasChunkAt(pos)) level.getChunkAt(pos);
        if (!isTeleporter(level.getBlockState(pos))) return null;
        if (level.getBlockEntity(pos) instanceof PowerUnitBlockEntityBase unit
                && !unit.isRemoved() && unit.spec() == PowerUnitSpec.TELEPORTER) return unit;
        return null;
    }
}
