package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.block.state.BlockState;

public final class PowerUnitBlockEntity extends PowerUnitBlockEntityBase {
    public PowerUnitBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(PowerUnitSpec.from(state).id).get(), pos, state);
    }
    private net.minecraftforge.common.util.LazyOptional<net.minecraftforge.fluids.capability.IFluidHandler> fluids = net.minecraftforge.common.util.LazyOptional.of(() -> new PowerFluidHandler(this));
    @Override public <T> net.minecraftforge.common.util.LazyOptional<T> getCapability(net.minecraftforge.common.capabilities.Capability<T> cap, net.minecraft.core.Direction side) {
        return spec().fluidFuel() && cap == net.minecraftforge.common.capabilities.ForgeCapabilities.FLUID_HANDLER ? fluids.cast() : super.getCapability(cap,side);
    }
    @Override public void invalidateCaps() { super.invalidateCaps(); fluids.invalidate(); }
    @Override public void reviveCaps() { super.reviveCaps(); fluids = net.minecraftforge.common.util.LazyOptional.of(() -> new PowerFluidHandler(this)); }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, mutableItems());
        savePower(tag);
    }
    @Override public CompoundTag getUpdateTag() {return spec().rotorVisual()?rotorVisualTag():super.getUpdateTag();}
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {return spec().rotorVisual()?net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this):null;}
    @Override public void load(CompoundTag tag) {
        if(loadRotorVisual(tag)) return;
        super.load(tag);
        ContainerHelper.loadAllItems(tag, mutableItems());
        loadPower(tag);
    }
}
