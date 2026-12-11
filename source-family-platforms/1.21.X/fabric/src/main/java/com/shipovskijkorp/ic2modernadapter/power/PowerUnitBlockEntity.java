package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.block.state.BlockState;

public final class PowerUnitBlockEntity extends PowerUnitBlockEntityBase {
    public PowerUnitBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(PowerUnitSpec.from(state).id).get(), pos, state);
    }
    private final PowerFluidStorage fluidStorage = new PowerFluidStorage(this);
    public PowerFluidStorage fluidStorage() { return fluidStorage; }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        ContainerHelper.saveAllItems(tag, mutableItems(), registries);
        savePower(tag);
    }
    @Override public CompoundTag getUpdateTag(HolderLookup.Provider registries) {return spec().rotorVisual()?rotorVisualTag():super.getUpdateTag(registries);}
    @Override public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {return spec().rotorVisual()?net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this):null;}
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        if(loadRotorVisual(tag)) return;
        super.loadAdditional(tag, registries);
        ContainerHelper.loadAllItems(tag, mutableItems(), registries);
        loadPower(tag);
    }
}
