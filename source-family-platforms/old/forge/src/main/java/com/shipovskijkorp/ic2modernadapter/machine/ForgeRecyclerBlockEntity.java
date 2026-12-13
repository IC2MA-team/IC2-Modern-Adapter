package com.shipovskijkorp.ic2modernadapter.machine;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.SidedInvWrapper;

public final class ForgeRecyclerBlockEntity extends RecyclerBlockEntity {
    private LazyOptional<IItemHandlerModifiable>[] items = SidedInvWrapper.create(this, Direction.values());
    public ForgeRecyclerBlockEntity(BlockPos pos, BlockState state) { super(pos,state); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (isRemoved()) return LazyOptional.empty();
        return cap == ForgeCapabilities.ITEM_HANDLER ? items[(side == null ? Direction.DOWN : side).ordinal()].cast() : super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); for (var item : items) item.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); items = SidedInvWrapper.create(this,Direction.values()); }
}
