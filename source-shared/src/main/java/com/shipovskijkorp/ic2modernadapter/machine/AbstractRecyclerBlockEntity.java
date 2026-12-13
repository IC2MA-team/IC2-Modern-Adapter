package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractRecyclerBlockEntity extends AbstractContainerProcessingMachine {
    protected AbstractRecyclerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, MachineSpec.RECYCLER, pos, state, SLOT_COUNT);
    }
    @Override protected int[] processingInputs() { return new int[]{SLOT_INPUT}; }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == SLOT_INPUT ? !stack.isEmpty() : super.canPlaceItem(slot, stack);
    }
    @Override protected Runnable planOperation() {
        ItemStack input = getItem(SLOT_INPUT);
        if (input.isEmpty()) return null;
        boolean allowed = RecyclerRules.producesScrap(BuiltInRegistries.ITEM.getKey(input.getItem()).toString());
        ItemStack scrap = allowed ? IC2Stacks.create("scrap") : ItemStack.EMPTY;
        // Blacklisted items are destroyed, even with a full output slot. Other items require room before rolling.
        if (allowed && (scrap.isEmpty() || !outputFits(scrap))) return null;
        return () -> {
            input.shrink(1);
            if (allowed && level.getRandom().nextInt(RecyclerRules.CHANCE) == 0) putOutput(scrap);
        };
    }
}
