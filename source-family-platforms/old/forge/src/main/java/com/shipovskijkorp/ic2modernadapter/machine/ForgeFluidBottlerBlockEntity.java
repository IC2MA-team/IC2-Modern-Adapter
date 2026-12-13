package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.storage.StorageFluidHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandlerModifiable;

public final class ForgeFluidBottlerBlockEntity extends FluidBottlerBlockEntity {
    private LazyOptional<IItemHandlerModifiable>[] items = net.minecraftforge.items.wrapper.SidedInvWrapper.create(this,Direction.values());
    private LazyOptional<IFluidHandler> fluids = LazyOptional.of(() -> new StorageFluidHandler(this));
    public ForgeFluidBottlerBlockEntity(BlockPos pos, BlockState state) { super(pos,state); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (isRemoved()) return LazyOptional.empty();
        if (cap == ForgeCapabilities.ITEM_HANDLER) return items[(side == null ? Direction.DOWN : side).ordinal()].cast();
        return cap == ForgeCapabilities.FLUID_HANDLER ? fluids.cast() : super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); for (var item : items) item.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); items = net.minecraftforge.items.wrapper.SidedInvWrapper.create(this,Direction.values()); fluids = LazyOptional.of(() -> new StorageFluidHandler(this)); }
}
