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
    @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);saveMachine(tag);ContainerHelper.saveAllItems(tag,contents());}
    @Override public void load(CompoundTag tag){super.load(tag);ContainerHelper.loadAllItems(tag,contents());loadMachine(tag);}
}
