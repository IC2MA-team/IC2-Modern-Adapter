package com.shipovskijkorp.ic2modernadapter.energy.cable;

import com.shipovskijkorp.ic2modernadapter.energy.grid.CableReadings;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Shared detector/splitter state for placed IC2 cables. */
public abstract class AbstractCableBlockEntity extends BlockEntity {
    private final EuCableVariant initialVariant;
    private final DetectorCableSignal detector;
    private boolean topologyInitialized;

    protected AbstractCableBlockEntity(
            BlockEntityType<?> type,
            EuCableVariant variant,
            BlockPos pos,
            BlockState state) {
        super(type, pos, state);
        this.initialVariant = variant;
        this.detector = variant.isDetector() ? new DetectorCableSignal() : null;
    }

    public final EuCableVariant variant() {
        EuCableVariant current = CableBlock.variant(getBlockState());
        return current == null ? initialVariant : current;
    }

    public final int getComparatorLevel() {
        return detector == null ? 0 : detector.comparator();
    }

    public final int getRedstoneLevel() {
        return detector == null ? 0 : detector.redstone();
    }

    public final void serverTick() {
        Level level = getLevel();
        if (level == null || level.isClientSide()) {
            return;
        }
        BlockState state = getBlockState();
        EuCableVariant current = CableBlock.variant(state);
        if (current == null) {
            return;
        }

        // Block-state connection flags are persisted, but neighbours may have changed while this
        // chunk was unloaded. Rebuild the visual/topology projection once after every BE load.
        if (!topologyInitialized) {
            topologyInitialized = true;
            BlockState refreshed = CableBlock.updateConnections(
                    CableBlock.updateSplitterState(state, level, worldPosition), level, worldPosition);
            if (!refreshed.equals(state)) {
                level.setBlock(worldPosition, refreshed, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
                state = refreshed;
                current = CableBlock.variant(state);
            }
            EuNetwork.invalidate(level, worldPosition);
            if (current.isDetector() && state.getValue(CableBlock.ACTIVE)) {
                // The saved appearance does not restore the circuit output.
                level.updateNeighborsAt(worldPosition, state.getBlock());
                level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
            }
        }

        if (state.getValue(CableBlock.FOAM) == CableBlock.SOFT && level.random.nextDouble() <
                com.shipovskijkorp.ic2modernadapter.content.item.FoamRules.cureChance(
                        com.shipovskijkorp.ic2modernadapter.content.block.ConstructionFoamBlock.curingLight(level, worldPosition), false)) {
            state = state.setValue(CableBlock.FOAM, CableBlock.HARD_DEFAULT);
            level.setBlock(worldPosition, state, net.minecraft.world.level.block.Block.UPDATE_ALL);
        }

        if (current.isSplitter()) {
            boolean active = !level.hasNeighborSignal(worldPosition);
            if (state.getValue(CableBlock.ACTIVE) != active) {
                BlockState updated = CableBlock.updateConnections(
                        state.setValue(CableBlock.ACTIVE, active), level, worldPosition);
                level.setBlock(worldPosition, updated, net.minecraft.world.level.block.Block.UPDATE_ALL);
                CableBlock.refreshAfterActiveChange(level, worldPosition);
                setChanged();
            }
            return;
        }

        if (detector == null || !detector.advance()) {
            return;
        }

        CableReadings stats = EuNetwork.getNodeStats(level, worldPosition);
        int previousRedstone = detector.redstone();
        int previousComparator = detector.comparator();
        detector.sample(stats.energyIn());
        boolean active = detector.redstone() > 0;

        if (state.getValue(CableBlock.ACTIVE) != active) {
            BlockState updated = state.setValue(CableBlock.ACTIVE, active);
            level.setBlock(worldPosition, updated, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
        if (previousRedstone != detector.redstone()) {
            level.updateNeighborsAt(worldPosition, state.getBlock());
        }
        if (previousComparator != detector.comparator()) {
            level.updateNeighbourForOutputSignal(worldPosition, state.getBlock());
        }
    }
}
