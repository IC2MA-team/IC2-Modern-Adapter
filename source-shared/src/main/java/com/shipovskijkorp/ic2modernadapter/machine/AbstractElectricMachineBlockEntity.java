package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks;
import java.util.Arrays;
import java.util.function.BooleanSupplier;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineUpgrades;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Loader-neutral base for IC2 electric processing machines.
 *
 * <p>The machine integration layer retains the electric-machine/processing split from
 * earlier unpublished maintainer development; see COMPLIANCE.md for provenance. The EU buffer, progress clock and repeat budget have separate
 * state owners; this class connects them to inventory, sided IO, upgrades, menus and persistence.</p>
 */
public abstract class AbstractElectricMachineBlockEntity extends BlockEntity
        implements WorldlyContainer, IEuEnergyStorage, MenuProvider {
    public static final int SLOT_INPUT = 0;
    public static final int SLOT_OUTPUT = 1;
    public static final int SLOT_DISCHARGE = 2;
    public static final int SLOT_UPGRADE_0 = 3;
    public static final int UPGRADE_SLOTS = 4;
    public static final int SLOT_COUNT = SLOT_UPGRADE_0 + UPGRADE_SLOTS;

    public static final int DATA_ENERGY = 0;
    public static final int DATA_CAPACITY = 1;
    public static final int DATA_PROGRESS = 2;
    public static final int DATA_MAX_PROGRESS = 3;
    public static final int DATA_MACHINE = 4;
    public static final int DATA_COUNT = 5;

    private static final int[] TOP_SLOTS = {SLOT_INPUT};
    private static final int[] SIDE_SLOTS = {SLOT_INPUT, SLOT_DISCHARGE, SLOT_UPGRADE_0, SLOT_UPGRADE_0 + 1, SLOT_UPGRADE_0 + 2, SLOT_UPGRADE_0 + 3};
    private static final int[] BOTTOM_SLOTS = {SLOT_OUTPUT};

    private final MachineSpec spec;
    private final NonNullList<ItemStack> items;
    private final MachineEnergyBuffer power = new MachineEnergyBuffer();
    private final ProcessingBatch processing = new ProcessingBatch();
    private final ProcessingClock clock;

    private final ContainerData menuData = new ContainerData() {
        @Override
        public int get(int index) {
            return switch (index) {
                case DATA_ENERGY -> (int) Math.min(Integer.MAX_VALUE, power.stored());
                case DATA_CAPACITY -> (int) Math.min(Integer.MAX_VALUE, getEuCapacity());
                case DATA_PROGRESS -> clock.elapsed();
                case DATA_MAX_PROGRESS -> clock.target();
                case DATA_MACHINE -> spec.ordinal();
                default -> index >= DATA_COUNT && index < DATA_COUNT + getExtraDataCount()
                        ? getExtraData(index - DATA_COUNT)
                        : 0;
            };
        }

        @Override
        public void set(int index, int value) {
            switch (index) {
                case DATA_ENERGY -> power.restore(value);
                case DATA_PROGRESS -> clock.restoreElapsed(value);
                case DATA_MAX_PROGRESS -> clock.restoreTarget(value);
                default -> {
                    if (index >= DATA_COUNT && index < DATA_COUNT + getExtraDataCount()) {
                        setExtraData(index - DATA_COUNT, value);
                    }
                }
            }
        }

        @Override
        public int getCount() {
            return DATA_COUNT + getExtraDataCount();
        }
    };

    protected AbstractElectricMachineBlockEntity(
            BlockEntityType<?> type,
            MachineSpec spec,
            BlockPos pos,
            BlockState state) {
        this(type, spec, pos, state, SLOT_COUNT);
    }

    protected AbstractElectricMachineBlockEntity(
            BlockEntityType<?> type,
            MachineSpec spec,
            BlockPos pos,
            BlockState state,
            int slotCount) {
        super(type, pos, state);
        if (slotCount < SLOT_COUNT) {
            throw new IllegalArgumentException("Machine slot count must be at least " + SLOT_COUNT + ": " + slotCount);
        }
        this.items = NonNullList.withSize(slotCount, ItemStack.EMPTY);
        this.spec = spec;
        this.clock = new ProcessingClock(spec.operationTicks());
        MachineSpec stateSpec = MachineSpec.fromBlockState(state);
        if (stateSpec != null && stateSpec != spec) {
            throw new IllegalArgumentException(
                    "Machine block entity type " + spec.blockEntityPath()
                            + " does not match block state variant " + stateSpec.contentPath());
        }
    }

    protected abstract MenuType<?> machineMenuType();

    protected int getExtraDataCount() {
        return 0;
    }

    protected int getExtraData(int index) {
        return 0;
    }

    protected void setExtraData(int index, int value) {
    }

    public final MachineSpec spec() {
        return spec;
    }

    public final ContainerData menuData() {
        return menuData;
    }

    protected final boolean chargeFromDischargeSlot() {
        if (getEuFree() <= 0L) {
            return false;
        }
        ItemStack stack = items.get(SLOT_DISCHARGE);
        if (stack.isEmpty()) {
            return false;
        }
        long free = getEuFree();
        long extracted = EuStorageItemHooks.dischargeIntoStorage(stack, free, getSinkTier(), false);
        long accepted = Math.min(free, Math.max(0L, extracted));
        if (accepted <= 0L) {
            return false;
        }
        power.credit(accepted);
        if (stack.isEmpty()) {
            items.set(SLOT_DISCHARGE, ItemStack.EMPTY);
        }
        return true;
    }

    protected final boolean useEnergy(long amount) {
        return power.consume(amount);
    }

    protected final void resetProgress() {
        clock.clear();
        clock.setTarget(upgradeRates().ticks());
    }

    protected final int processingProgress() { return clock.elapsed(); }
    protected final int processingTarget() { return clock.target(); }
    protected final boolean processingComplete() { return clock.complete(); }
    protected final boolean advanceProcessing() { return clock.advance(); }
    protected final boolean advanceProcessing(int ticks) { return clock.advance(ticks); }
    protected final void clearProcessingProgress() { clock.clear(); }

    protected final boolean canOutput(ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        ItemStack output = items.get(SLOT_OUTPUT);
        if (output.isEmpty()) {
            return stack.getCount() <= stack.getMaxStackSize();
        }
        if (!canStacksMerge(output, stack)) {
            return false;
        }
        return output.getCount() + stack.getCount() <= output.getMaxStackSize();
    }

    protected final void insertOutput(ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        ItemStack output = items.get(SLOT_OUTPUT);
        if (output.isEmpty()) {
            items.set(SLOT_OUTPUT, stack.copy());
        } else if (canStacksMerge(output, stack)) {
            output.grow(stack.getCount());
        }
    }

    protected final boolean canStacksMerge(ItemStack left, ItemStack right) {
        if (left.isEmpty() || right.isEmpty() || left.getItem() != right.getItem()) {
            return false;
        }
        return ArmorVersionSupport.same(left, right);
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable(spec.translationKey());
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, Inventory inventory, Player player) {
        return new com.shipovskijkorp.ic2modernadapter.menu.MachineMenu(
                machineMenuType(), containerId, inventory, this, menuData);
    }

    @Override
    public int getContainerSize() {
        return items.size();
    }

    @Override
    public boolean isEmpty() {
        for (ItemStack stack : items) {
            if (!stack.isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getItem(int slot) {
        return items.get(slot);
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        ItemStack result = ContainerHelper.removeItem(items, slot, amount);
        if (!result.isEmpty()) {
            setChanged();
        }
        return result;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        return ContainerHelper.takeItem(items, slot);
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxStackSize()) {
            stack.setCount(getMaxStackSize());
        }
        setChanged();
    }

    @Override
    public boolean stillValid(Player player) {
        Level level = getLevel();
        if (level == null || level.getBlockEntity(worldPosition) != this) {
            return false;
        }
        double dx = player.getX() - (worldPosition.getX() + 0.5D);
        double dy = player.getY() - (worldPosition.getY() + 0.5D);
        double dz = player.getZ() - (worldPosition.getZ() + 0.5D);
        return dx * dx + dy * dy + dz * dz <= 64.0D;
    }

    @Override
    public void clearContent() {
        for (int slot = 0; slot < items.size(); slot++) {
            items.set(slot, ItemStack.EMPTY);
        }
        setChanged();
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        return switch (slot) {
            case SLOT_INPUT -> LegacyMachineRecipeRegistry.isInput(spec, stack);
            case SLOT_DISCHARGE -> EuStorageItemHooks.canDischarge(stack, getSinkTier());
            case SLOT_UPGRADE_0, SLOT_UPGRADE_0 + 1, SLOT_UPGRADE_0 + 2, SLOT_UPGRADE_0 + 3 -> acceptsUpgrade(stack);
            default -> false;
        };
    }

    protected final boolean acceptsUpgrade(ItemStack stack) {
        return MachineUpgrades.accepts(spec.contentPath(), stack);
    }

    protected static boolean isUpgradeSlot(int slot) {
        return slot >= SLOT_UPGRADE_0 && slot < SLOT_UPGRADE_0 + UPGRADE_SLOTS;
    }

    protected ProcessingUpgradeRates upgradeRates() {
        return MachineUpgrades.rates(this, spec.contentPath(), SLOT_UPGRADE_0, UPGRADE_SLOTS,
                spec.operationTicks(), spec.euPerTick(), spec.capacityEu(), spec.tier());
    }

    protected final void prepareProcessingTick() {
        int ticks = upgradeRates().ticks();
        if (clock.retime(ticks)) setChanged();
    }

    /** The first completed operation pays for the tick. Further operations in the same tick
     * use the same charged processing budget, and each rechecks the recipe and output space. */
    protected final boolean processUpgraded(BooleanSupplier step) {
        return processing.run(step, clock::elapsed, () -> upgradeRates().operations());
    }

    protected final boolean useProcessingEnergy() {
        return processing.pay(() -> useEnergy(upgradeRates().demand()));
    }

    protected int[] upgradeInputs() { return new int[]{SLOT_INPUT}; }
    protected int[] upgradeOutputs() { return new int[]{SLOT_OUTPUT}; }
    protected final void tickMachineUpgrades() {
        MachineUpgrades.tick(this, this, spec.contentPath(), SLOT_UPGRADE_0, UPGRADE_SLOTS, upgradeInputs(), upgradeOutputs());
    }

    public static boolean isUpgradeStack(ItemStack stack) {
        net.minecraft.resources.ResourceLocation id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && "ic2ma".equals(id.getNamespace()) && stack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.reactor.ReactorUpgradeItem;
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) {
            return TOP_SLOTS.clone();
        }
        if (side == Direction.DOWN) {
            return BOTTOM_SLOTS.clone();
        }
        return SIDE_SLOTS.clone();
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return !isUpgradeSlot(slot) && canPlaceItem(slot, stack) && Arrays.stream(getSlotsForFace(side == null ? Direction.NORTH : side)).anyMatch(value -> value == slot);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == SLOT_OUTPUT && side == Direction.DOWN;
    }

    @Override
    public long getEuStored() {
        return power.stored();
    }

    @Override
    public long getEuCapacity() {
        return upgradeRates().capacity();
    }

    @Override
    public int getSinkTier() {
        return upgradeRates().tier();
    }

    @Override
    public int getSourceTier() {
        return 0;
    }

    @Override
    public long insertEu(long amount, Direction from, boolean simulate) {
        if (amount <= 0L || !canInsert(from)) {
            return 0L;
        }
        long accepted = power.accept(amount, getEuCapacity(), simulate);
        if (!simulate && accepted > 0L) setChanged();
        return accepted;
    }

    @Override
    public long extractEu(long amount, Direction to, boolean simulate) {
        return 0L;
    }

    @Override
    public boolean canInsert(Direction from) {
        return from != null;
    }

    @Override
    public boolean canExtract(Direction to) {
        return false;
    }

    protected final NonNullList<ItemStack> mutableItems() {
        return items;
    }

    protected final void setMachineActive(boolean active) {
        Level level = getLevel();
        if (level == null) {
            return;
        }
        BlockState state = getBlockState();
        if (!state.hasProperty(MachineFacingBlock.ACTIVE)
                || state.getValue(MachineFacingBlock.ACTIVE) == active) {
            return;
        }
        level.setBlock(worldPosition, state.setValue(MachineFacingBlock.ACTIVE, active), 3);
    }

    protected final void saveMachineState(CompoundTag tag) {
        tag.putLong("energy", Math.max(0L, power.stored()));
        tag.putInt("progress", Math.max(0, clock.elapsed()));
        tag.putInt("maxProgress", Math.max(1, clock.target()));
    }

    protected final void loadMachineState(CompoundTag tag) {
        power.restore(tag.getLong("energy"));
        clock.restoreElapsed(tag.getInt("progress"));
        clock.restoreTarget(tag.contains("maxProgress") ? tag.getInt("maxProgress") : spec.operationTicks());
    }

    private long getEuFree() {
        return power.free(getEuCapacity());
    }
}
