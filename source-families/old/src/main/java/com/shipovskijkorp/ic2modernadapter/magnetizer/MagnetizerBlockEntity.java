package com.shipovskijkorp.ic2modernadapter.magnetizer;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.level.block.state.BlockState;

public final class MagnetizerBlockEntity extends AbstractMagnetizerBlockEntity {
    public MagnetizerBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(PATH).get(), pos, state);
    }
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        ContainerHelper.saveAllItems(tag, mutableItems());
        saveMagnetizer(tag);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);
        mutableItems().clear();
        ContainerHelper.loadAllItems(tag, mutableItems());
        loadMagnetizer(tag);
    }
}
