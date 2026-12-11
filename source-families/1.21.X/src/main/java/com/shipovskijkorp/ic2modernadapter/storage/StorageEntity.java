package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public class StorageEntity extends StorageEntityBase {
    public StorageEntity(StorageSpec spec, BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(spec.id).get(), spec, pos, state);
    }
    @Override protected void writeContents(CompoundTag tag) {
        if (getContainerSize() > 0 && !isEmpty()) ContainerHelper.saveAllItems(tag, items, level.registryAccess());
        saveFluid(tag);
    }
    @Override protected void readContents(CompoundTag tag) {
        clearContent();
        if (getContainerSize() > 0) ContainerHelper.loadAllItems(tag, items, level.registryAccess());
        loadFluid(tag);
    }
    @Override protected void saveAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (getContainerSize() > 0) ContainerHelper.saveAllItems(tag, items, registries);
        saveFluid(tag);
    }
    @Override protected void loadAdditional(CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < items.size(); i++) items.set(i, ItemStack.EMPTY);
        if (getContainerSize() > 0) ContainerHelper.loadAllItems(tag, items, registries);
        loadFluid(tag);
    }
}
