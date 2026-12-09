package com.shipovskijkorp.ic2modernadapter.luminator;

import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;
import com.shipovskijkorp.ic2modernadapter.content.block.LegacyTeBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.LegacyVariantFacingBlock;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.cable.CableBlock;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.platform.PlatformServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Flat, face-mounted LV lamp. Internal quarter-EU units avoid rounding the per-tick cost. */
public abstract class AbstractLuminatorBlockEntity extends BlockEntity implements IEuEnergyStorage {
    public static final String PATH = "luminator_flat";
    public static final String KEY = "te/" + PATH;
    public static final int VARIANT_INDEX = OriginalContentManifest.get().stackVariantIndex(KEY);
    private static final long GRID_CAPACITY = 5;
    private static final long MANUAL_CAPACITY = 10_000;
    private static final long UNITS_PER_EU = 4;
    private long energyQ;
    private boolean invertRedstone;
    private boolean initialized;

    protected AbstractLuminatorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static boolean isLuminator(BlockState state) {
        return state.getBlock() instanceof LegacyTeBlock && state.getValue(LegacyVariantFacingBlock.VARIANT) == VARIANT_INDEX;
    }

    private static final java.util.Map<Direction, VoxelShape> SHAPES = java.util.Map.of(
            Direction.UP, Block.box(0, 0, 0, 16, 1, 16),
            Direction.DOWN, Block.box(0, 15, 0, 16, 16, 16),
            Direction.NORTH, Block.box(0, 0, 15, 16, 16, 16),
            Direction.SOUTH, Block.box(0, 0, 0, 16, 16, 1),
            Direction.EAST, Block.box(0, 0, 0, 1, 16, 16),
            Direction.WEST, Block.box(15, 0, 0, 16, 16, 16));

    public static VoxelShape shape(Direction facing) { return SHAPES.get(facing); }

    private Direction facing() {
        return getBlockState().getValue(LegacyVariantFacingBlock.FACING);
    }

    public static boolean validSupport(LevelReader level, BlockPos pos, Direction facing) {
        BlockPos support = pos.relative(facing.getOpposite());
        if (level.isOutsideBuildHeight(support)) return false;
        // A chunk border is not a missing support. Recheck when it becomes available.
        if (!level.hasChunkAt(support)) return true;
        BlockState state = level.getBlockState(support);
        if (state.isFaceSturdy(level, support, facing) || state.getBlock() instanceof CableBlock) return true;
        IEuEnergyStorage endpoint = PlatformServices.eu(level.getBlockEntity(support));
        return endpoint != null && endpoint.getSourceTier() > 0;
    }

    public boolean checkSupport() {
        Level level = getLevel();
        if (level == null || level.isClientSide() || isRemoved()) return false;
        if (validSupport(level, worldPosition, facing())) return true;
        level.destroyBlock(worldPosition, true);
        return false;
    }

    public void serverTick() {
        Level level = getLevel();
        if (level == null || level.isClientSide() || !isLuminator(getBlockState())) return;
        if (!initialized) {
            if (!checkSupport()) return;
            if (level.hasChunkAt(worldPosition.relative(facing().getOpposite()))) {
                initialized = true;
                EuNetwork.invalidate(level, worldPosition);
                level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
            }
        }
        int before = comparatorLevel();
        boolean lit = (level.hasNeighborSignal(worldPosition) != invertRedstone) && energyQ > 0;
        if (lit) {
            --energyQ;
            setChanged();
        }
        BlockState state = getBlockState();
        if (state.getValue(LegacyVariantFacingBlock.ACTIVE) != lit) {
            level.setBlock(worldPosition, state.setValue(LegacyVariantFacingBlock.ACTIVE, lit), Block.UPDATE_ALL);
        }
        updateComparator(before);
    }

    public void toggleRedstone() {
        invertRedstone = !invertRedstone;
        setChanged();
    }

    /** Charging with an energy-supplying item takes priority over toggling redstone. */
    public void activate(ItemStack held) {
        long free = Math.max(0, MANUAL_CAPACITY * UNITS_PER_EU - energyQ) / UNITS_PER_EU;
        long moved = EuItemManager.discharge(held, free, getSinkTier(), true, true, false);
        if (moved > 0) {
            int before = comparatorLevel();
            energyQ += moved * UNITS_PER_EU;
            setChanged();
            updateComparator(before);
        } else {
            toggleRedstone();
        }
    }

    public int comparatorLevel() {
        return (int) Math.min(15, energyQ * 15 / (GRID_CAPACITY * UNITS_PER_EU));
    }

    private void updateComparator(int before) {
        if (getLevel() != null && before != comparatorLevel()) {
            getLevel().updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        }
    }

    @Override public long getEuStored() { return energyQ / UNITS_PER_EU; }
    @Override public long getEuCapacity() { return GRID_CAPACITY; }
    @Override public int getSinkTier() { return 1; }
    @Override public int getSourceTier() { return 0; }
    @Override public boolean canInsert(Direction from) { return from == facing().getOpposite(); }
    @Override public boolean canExtract(Direction to) { return false; }
    @Override public long extractEu(long amount, Direction to, boolean simulate) { return 0; }
    @Override public double getDemandedEnergy() { return Math.max(0, GRID_CAPACITY - energyQ / (double) UNITS_PER_EU); }

    @Override
    public long insertEu(long amount, Direction from, boolean simulate) {
        if (amount <= 0 || !canInsert(from)) return 0;
        long accepted = Math.min(amount, Math.max(0, GRID_CAPACITY * UNITS_PER_EU - energyQ) / UNITS_PER_EU);
        if (!simulate && accepted > 0) {
            int before = comparatorLevel();
            energyQ += accepted * UNITS_PER_EU;
            setChanged();
            updateComparator(before);
        }
        return accepted;
    }

    protected void saveLamp(CompoundTag tag) {
        tag.putLong("energy_q", energyQ);
        tag.putBoolean("invert", invertRedstone);
    }

    protected void loadLamp(CompoundTag tag) {
        energyQ = Math.max(0, Math.min(MANUAL_CAPACITY * UNITS_PER_EU, tag.getLong("energy_q")));
        invertRedstone = tag.getBoolean("invert");
        initialized = false;
    }
}
