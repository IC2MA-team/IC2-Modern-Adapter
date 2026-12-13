package com.shipovskijkorp.ic2modernadapter.explosive;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Redstone is evaluated on first server tick after load and when neighbors change. */
abstract class ExplosiveBlockEntityBase extends BlockEntity {
    private final ExplosiveRedstoneInput redstone = new ExplosiveRedstoneInput();
    private boolean priming;

    protected ExplosiveBlockEntityBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    final boolean beginIgnition() {
        if (priming) return false;
        priming = true;
        return true;
    }

    final void endIgnition() { priming = false; }

    final void initialRedstoneTick() {
        if (!redstone.initialized()) refreshRedstone();
    }

    final void refreshRedstone() {
        if (level == null || level.isClientSide() || isRemoved()
                || level.getBlockEntity(worldPosition) != this) return;
        if (!(level.getBlockState(worldPosition).getBlock() instanceof ExplosiveBlockBase block)) return;
        if (redstone.update(level.getBestNeighborSignal(worldPosition))) {
            block.ignite(level, worldPosition, null, false);
        }
    }
}
