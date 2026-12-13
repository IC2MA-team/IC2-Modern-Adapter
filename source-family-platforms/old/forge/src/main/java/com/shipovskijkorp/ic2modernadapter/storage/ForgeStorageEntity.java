package com.shipovskijkorp.ic2modernadapter.storage;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.wrapper.InvWrapper;

public final class ForgeStorageEntity extends StorageEntity {
    private LazyOptional<IFluidHandler> fluids=LazyOptional.of(()->new StorageFluidHandler(this));
    private LazyOptional<IItemHandler> inventory=LazyOptional.of(()->new InvWrapper(this));
    public ForgeStorageEntity(StorageSpec spec, BlockPos pos, BlockState state) { super(spec,pos,state); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        if (isRemoved()) return LazyOptional.empty();
        if (cap==ForgeCapabilities.FLUID_HANDLER && !spec().box()) return fluids.cast();
        if (cap==ForgeCapabilities.ITEM_HANDLER && spec().box()) return inventory.cast();
        return super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); inventory.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); fluids=LazyOptional.of(()->new StorageFluidHandler(this)); inventory=LazyOptional.of(()->new InvWrapper(this)); }
}
