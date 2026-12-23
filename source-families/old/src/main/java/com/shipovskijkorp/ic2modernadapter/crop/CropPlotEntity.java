package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public final class CropPlotEntity extends CropPlotEntityBase {
    public CropPlotEntity(BlockPos pos,BlockState state){super(IC2ContentRegistries.blockEntityType("crop").get(),pos,state);}
    @Override protected void saveAdditional(CompoundTag tag){super.saveAdditional(tag);saveCrop(tag);}
    @Override public void load(CompoundTag tag){super.load(tag);loadCrop(tag);}
}
