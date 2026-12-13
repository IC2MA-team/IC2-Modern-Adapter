package com.shipovskijkorp.ic2modernadapter.explosive;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public final class NukeBlockEntity extends NukeBlockEntityBase {
    public NukeBlockEntity(BlockPos pos,BlockState state) {super(pos,state);}
    @Override protected void saveAdditional(CompoundTag tag) {
        super.saveAdditional(tag);var items=NonNullList.withSize(2,ItemStack.EMPTY);
        for(int i=0;i<2;i++) items.set(i,inventory.getItem(i));ContainerHelper.saveAllItems(tag,items);
    }
    @Override public void load(CompoundTag tag) {
        super.load(tag);var items=NonNullList.withSize(2,ItemStack.EMPTY);ContainerHelper.loadAllItems(tag,items);
        for(int i=0;i<2;i++) inventory.setItem(i,items.get(i));
    }
}
