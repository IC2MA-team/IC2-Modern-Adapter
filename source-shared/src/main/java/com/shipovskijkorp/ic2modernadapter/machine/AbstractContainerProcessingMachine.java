package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Shared processing loop for non-enumerable recipes. All plans are side-effect-free until committed. */
public abstract class AbstractContainerProcessingMachine extends AbstractElectricMachineBlockEntity {
    protected AbstractContainerProcessingMachine(BlockEntityType<?> type, MachineSpec spec, BlockPos pos, BlockState state, int slots) {
        super(type, spec, pos, state, slots);
    }
    protected abstract Runnable planOperation();
    protected abstract int[] processingInputs();
    @Override protected int[] upgradeInputs() { return processingInputs(); }
    public int comparatorLevel() { return Math.min(15, 15 * processingProgress() / Math.max(1, processingTarget())); }
    protected final boolean outputFits(ItemStack stack) {
        if (stack.isEmpty()) return true;
        ItemStack current = getItem(SLOT_OUTPUT);
        return current.isEmpty() ? stack.getCount() <= stack.getMaxStackSize()
                : ArmorVersionSupport.same(current, stack) && current.getCount() + stack.getCount() <= current.getMaxStackSize();
    }
    protected final void putOutput(ItemStack stack) {
        if (stack.isEmpty()) return;
        ItemStack current = getItem(SLOT_OUTPUT);
        if (current.isEmpty()) setItem(SLOT_OUTPUT, stack.copy());
        else current.grow(stack.getCount());
    }
    public final void serverTick() {
        if (level == null || level.isClientSide() || isRemoved()) return;
        int oldComparator = comparatorLevel();
        ProcessingUpgradeRates rates = upgradeRates();
        prepareProcessingTick();
        boolean charged = chargeFromDischargeSlot();
        Runnable operation = planOperation();
        boolean active = operation != null && useEnergy(rates.demand());
        if (active) {
            if (advanceProcessing()) {
                // The input and tank have finite capacity; every successful operation consumes an item or changes fluid.
                for (int i = 0; operation != null && i < Math.min(rates.operations(), 8192); i++) {
                    operation.run();
                    operation = planOperation();
                }
                clearProcessingProgress();
            }
        } else if (operation == null && processingProgress() != 0) {
            clearProcessingProgress();
            setChanged();
        }
        if (active || charged) setChanged();
        setMachineActive(active);
        tickMachineUpgrades();
        if (oldComparator != comparatorLevel()) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }
}
