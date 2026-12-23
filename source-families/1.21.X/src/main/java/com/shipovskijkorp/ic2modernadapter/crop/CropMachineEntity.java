package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.block.state.BlockState;

public final class CropMachineEntity extends CropMachineEntityBase {
    public CropMachineEntity(BlockPos pos,BlockState state){
        super(IC2ContentRegistries.blockEntityType(MachineFacingBlock.path(state)).get(),pos,state);
    }
    @Override protected void saveAdditional(CompoundTag tag,net.minecraft.core.HolderLookup.Provider registries){super.saveAdditional(tag,registries);saveMachine(tag);ContainerHelper.saveAllItems(tag,contents(),registries);}
    @Override protected void loadAdditional(CompoundTag tag,net.minecraft.core.HolderLookup.Provider registries){super.loadAdditional(tag,registries);ContainerHelper.loadAllItems(tag,contents(),registries);loadMachine(tag);}
}
