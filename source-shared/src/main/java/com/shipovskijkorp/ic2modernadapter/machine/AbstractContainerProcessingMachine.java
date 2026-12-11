package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.platform.storage.PlatformStorage;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorPartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
    protected boolean supportsFluidUpgrades() { return false; }
    private ProcessingUpgradeRates rates() {
        int overclock = 0, transformer = 0, storage = 0;
        for (int i = SLOT_UPGRADE_0; i < SLOT_UPGRADE_0 + UPGRADE_SLOTS; i++) {
            ItemStack stack = getItem(i);
            switch (ContentIdentity.itemPath(stack)) {
                case "overclocker_upgrade" -> overclock += stack.getCount();
                case "transformer_upgrade" -> transformer += stack.getCount();
                case "energy_storage_upgrade" -> storage += stack.getCount();
                default -> { }
            }
        }
        return ProcessingUpgradeRates.calculate(spec().operationTicks(), (int)spec().euPerTick(), (int)spec().capacityEu(), spec().tier(), overclock, transformer, storage);
    }
    @Override public long getEuCapacity() { return rates().capacity(); }
    @Override public int getSinkTier() { return rates().tier(); }
    public int comparatorLevel() { return Math.min(15, 15 * progress / Math.max(1, maxProgress)); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot >= SLOT_UPGRADE_0 && slot < SLOT_UPGRADE_0 + UPGRADE_SLOTS) {
            return acceptsUpgrade(stack, supportsFluidUpgrades());
        }
        return super.canPlaceItem(slot, stack);
    }
    public static boolean acceptsUpgrade(ItemStack stack, boolean fluids) {
        return switch (ContentIdentity.itemPath(stack)) {
                case "overclocker_upgrade", "transformer_upgrade", "energy_storage_upgrade", "ejector_upgrade", "pulling_upgrade" -> true;
                case "fluid_ejector_upgrade", "fluid_pulling_upgrade" -> fluids;
                default -> false;
        };
    }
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
        ProcessingUpgradeRates rates = rates();
        if (maxProgress != rates.ticks()) {
            progress = (int)Math.min(rates.ticks()-1, Math.floor(progress * (double)rates.ticks() / Math.max(1,maxProgress) + 0.1));
            maxProgress = rates.ticks();
            setChanged();
        }
        clampStoredEnergy();
        boolean charged = chargeFromDischargeSlot();
        Runnable operation = planOperation();
        boolean active = operation != null && useEnergy(rates.demand());
        if (active) {
            if (++progress >= maxProgress) {
                // The input and tank have finite capacity; every successful operation consumes an item or changes fluid.
                for (int i = 0; operation != null && i < Math.min(rates.operations(), 8192); i++) {
                    operation.run();
                    operation = planOperation();
                }
                progress = 0;
            }
        } else if (operation == null && progress != 0) {
            progress = 0;
            setChanged();
        }
        if (active || charged) setChanged();
        setMachineActive(active);
        tickTransfers();
        if (oldComparator != comparatorLevel()) level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
    }
    private void tickTransfers() {
        for (int i = SLOT_UPGRADE_0; i < SLOT_UPGRADE_0 + UPGRADE_SLOTS; i++) {
            ItemStack upgrade = getItem(i);
            String path = ContentIdentity.itemPath(upgrade);
            boolean pull = "pulling_upgrade".equals(path), push = "ejector_upgrade".equals(path);
            var fluidUpgrade = supportsFluidUpgrades() ? ReactorPartBlockEntity.upgradeSpec(upgrade) : null;
            if (!pull && !push && fluidUpgrade == null) continue;
            int direction = IC2Stacks.electricData(upgrade).getByte("dir");
            int rate = 1 << (2 * Math.min(4, Math.max(0, upgrade.getCount() - 1)));
            for (Direction side : Direction.values()) {
                if (direction >= 1 && direction <= 6 && direction != side.get3DDataValue()+1) continue;
                BlockPos adjacentPos = worldPosition.relative(side);
                if (!level.hasChunkAt(adjacentPos)) continue;
                if (fluidUpgrade != null) {
                    var own = PlatformStorage.fluids(level, worldPosition, side);
                    var adjacent = PlatformStorage.fluids(level, adjacentPos, side.getOpposite());
                    if (own != null && adjacent != null) {
                        if (fluidUpgrade.pulling()) adjacent.moveTo(own, f -> true, fluidUpgrade.rate(), false);
                        else own.moveTo(adjacent, f -> true, fluidUpgrade.rate(), false);
                    }
                } else {
                    var adjacent = PlatformStorage.items(level, adjacentPos, side.getOpposite());
                    if (adjacent == null) continue;
                    if (push) {
                        ItemStack output = getItem(SLOT_OUTPUT);
                        if (output.isEmpty()) continue;
                        ItemStack offered = output.copyWithCount(Math.min(rate, output.getCount()));
                        int count = offered.getCount();
                        ItemStack remainder = adjacent.insert(offered, false);
                        int moved = Math.max(0, Math.min(count, count - remainder.getCount()));
                        if (moved > 0) { output.shrink(moved); setChanged(); }
                    } else {
                        int remaining = rate;
                        for (ItemStack resource : adjacent.resources()) {
                            for (int slot : processingInputs()) {
                                if (remaining <= 0 || !canPlaceItem(slot, resource)) continue;
                                ItemStack current = getItem(slot);
                                if (!current.isEmpty() && !ArmorVersionSupport.same(current, resource)) continue;
                                int free = Math.min(getMaxStackSize(), resource.getMaxStackSize()) - current.getCount();
                                if (free <= 0) continue;
                                ItemStack moved = adjacent.extract(resource, Math.min(free, remaining), false);
                                if (moved.isEmpty()) continue;
                                if (current.isEmpty()) setItem(slot, moved); else current.grow(moved.getCount());
                                remaining -= moved.getCount(); setChanged();
                            }
                            if (remaining <= 0) break;
                        }
                    }
                }
            }
        }
    }
}
