package com.shipovskijkorp.ic2modernadapter.tesla;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;

public final class TeslaBlockEntity extends AbstractTeslaBlockEntity {
    public TeslaBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(PATH).get(), pos, state);
    }
    @Override protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        saveTesla(tag);
    }
    @Override protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        loadTesla(tag);
    }
}
