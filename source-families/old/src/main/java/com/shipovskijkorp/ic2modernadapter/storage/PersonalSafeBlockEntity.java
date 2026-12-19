package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class PersonalSafeBlockEntity extends AbstractPersonalSafeBlockEntity {
    public PersonalSafeBlockEntity(BlockPos pos, BlockState state) {
        super(IC2ContentRegistries.blockEntityType(PersonalSafeBlock.PATH).get(), pos, state);
    }

    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);
        saveOwner(tag);
        ContainerHelper.saveAllItems(tag, savedItems());
    }

    @Override public void load(CompoundTag tag) {
        super.load(tag);
        loadOwner(tag);
        var contents = NonNullList.withSize(StorageSpec.PERSONAL_SAFE.slots, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag, contents);
        restoreItems(contents);
    }
}
