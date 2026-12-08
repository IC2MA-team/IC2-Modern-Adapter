package com.shipovskijkorp.ic2modernadapter.reactor;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class PlatformReactorPart extends ReactorPartBlockEntity {
    public PlatformReactorPart(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type,pos,state); }
    @Override protected void saveAdditional(net.minecraft.nbt.CompoundTag tag) {
        super.saveAdditional(tag);
        if (isFluidPort() && !upgrades().getItem(0).isEmpty()) tag.put("portUpgrade", upgrades().getItem(0).save(new net.minecraft.nbt.CompoundTag()));
    }
    @Override public void load(net.minecraft.nbt.CompoundTag tag) {
        super.load(tag);
        if (isFluidPort()) upgrades().setItem(0, net.minecraft.world.item.ItemStack.of(tag.getCompound("portUpgrade")));
    }
}
