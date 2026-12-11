package com.shipovskijkorp.ic2modernadapter.magnetizer;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Basic LV magnetizer endpoint used by isolated iron-fence lift columns. */
public abstract class AbstractMagnetizerBlockEntity extends BlockEntity implements IEuEnergyStorage {
    public static final String PATH = "magnetizer";
    private int units;
    private boolean initialized;
    protected AbstractMagnetizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    public static boolean isMagnetizer(BlockState state) { return PATH.equals(MachineFacingBlock.path(state)); }
    public boolean canBoost() { return units >= MagnetizerRules.BOOST_UNITS; }
    public void boost(int providers) {
        if (level == null || level.isClientSide() || !canBoost()) return;
        units -= MagnetizerRules.share(providers);
        changed();
    }
    public void serverTick() {
        if (level == null || level.isClientSide()) return;
        if (!initialized) { initialized = true; EuNetwork.invalidate(level,worldPosition); }
        syncActive();
    }
    private void changed() { setChanged(); syncActive(); }
    private void syncActive() {
        if (level != null && !level.isClientSide() && isMagnetizer(getBlockState())
                && getBlockState().getValue(MachineFacingBlock.ACTIVE) != canBoost())
            level.setBlock(worldPosition,getBlockState().setValue(MachineFacingBlock.ACTIVE,canBoost()),Block.UPDATE_CLIENTS);
    }
    @Override public long getEuStored() { return units / MagnetizerRules.UNITS_PER_EU; }
    @Override public long getEuCapacity() { return 100; }
    @Override public int getSinkTier() { return 1; }
    @Override public int getSourceTier() { return 0; }
    @Override public boolean canInsert(Direction from) { return true; }
    @Override public boolean canExtract(Direction to) { return false; }
    @Override public long extractEu(long amount, Direction to, boolean simulate) { return 0; }
    @Override public double getDemandedEnergy() { return (MagnetizerRules.CAPACITY_UNITS - units) / (double)MagnetizerRules.UNITS_PER_EU; }
    @Override public long insertEu(long amount, Direction from, boolean simulate) {
        long accepted = Math.min(Math.max(0,amount), (MagnetizerRules.CAPACITY_UNITS-units)/MagnetizerRules.UNITS_PER_EU);
        if (!simulate && accepted > 0) { units += (int)accepted * MagnetizerRules.UNITS_PER_EU; changed(); }
        return accepted;
    }
    protected void saveMagnetizer(CompoundTag tag) { tag.putInt("energy_units",units); }
    protected void loadMagnetizer(CompoundTag tag) {
        units = Math.max(0,Math.min(MagnetizerRules.CAPACITY_UNITS,tag.getInt("energy_units")));
        initialized = false;
    }
}
