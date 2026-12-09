package com.shipovskijkorp.ic2modernadapter.reactor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.util.LazyOptional;
import net.minecraftforge.fluids.capability.IFluidHandler;

public final class ForgeReactorPart extends ReactorPartBlockEntity {
    private LazyOptional<IFluidHandler> fluids = LazyOptional.of(() -> new ReactorFluidHandler(this));
    public ForgeReactorPart(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
        ReactorStructure.Kind variant = ReactorStructure.kind(getBlockState());
        if (cap == ForgeCapabilities.FLUID_HANDLER && (variant == ReactorStructure.Kind.CHAMBER || variant == ReactorStructure.Kind.FLUID_PORT)) return fluids.cast();
        return super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); fluids = LazyOptional.of(() -> new ReactorFluidHandler(this)); }
    @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        if (isFluidPort() && !upgrades().getItem(0).isEmpty()) tag.put("portUpgrade", upgrades().getItem(0).save(new net.minecraft.nbt.CompoundTag()));
    }
    @Override public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        if (isFluidPort()) upgrades().setItem(0, net.minecraft.world.item.ItemStack.of(tag.getCompound("portUpgrade")));
    }
}
