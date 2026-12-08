package com.shipovskijkorp.ic2modernadapter.reactor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class PlatformReactorPart extends ReactorPartBlockEntity {
    public PlatformReactorPart(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.saveAdditional(tag,registries);
        if (isFluidPort() && !upgrades().getItem(0).isEmpty()) tag.put("portUpgrade", upgrades().getItem(0).save(registries));
    }
    @Override protected void loadAdditional(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries) {
        super.loadAdditional(tag,registries);
        if (isFluidPort()) upgrades().setItem(0, net.minecraft.world.item.ItemStack.parseOptional(registries, tag.getCompound("portUpgrade")));
    }
}
