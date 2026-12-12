package com.shipovskijkorp.ic2modernadapter.magnetizer;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks;
import com.shipovskijkorp.ic2modernadapter.menu.MagnetizerMenu;
import com.shipovskijkorp.ic2modernadapter.machine.MachinePlatform;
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
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** LV iron-pole lift, with the original discharge and four upgrade slots. */
public abstract class AbstractMagnetizerBlockEntity extends BlockEntity implements IEuEnergyStorage, WorldlyContainer, MenuProvider {
    public static final String PATH = "magnetizer";
    public static final int DISCHARGE = 0, UPGRADE_START = 1, SLOT_COUNT = 5, DATA_COUNT = 3;
    private static final int[] NO_AUTOMATION_SLOTS = {};
    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    // Long is needed for 256 storage upgrades, including fractional EU used by shared lift columns.
    private long units;
    private int capacity = MagnetizerRules.BASE_CAPACITY;
    private int tier = 1;
    private boolean initialized;
    private final ContainerData data = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> (int) (units / MagnetizerRules.UNITS_PER_EU);
                case 1 -> (int) (units % MagnetizerRules.UNITS_PER_EU);
                case 2 -> capacity;
                default -> 0;
            };
        }
        @Override public void set(int index, int value) { /* server data is authoritative */ }
        @Override public int getCount() { return DATA_COUNT; }
    };

    protected AbstractMagnetizerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }
    public static boolean isMagnetizer(BlockState state) { return PATH.equals(MachineFacingBlock.path(state)); }
    public boolean canBoost() { return units >= MagnetizerRules.BOOST_UNITS; }
    public void boost(int providers) {
        if (level == null || level.isClientSide() || !canBoost()) return;
        units -= MagnetizerRules.share(providers);
        energyChanged();
    }
    public void serverTick() {
        if (level == null || level.isClientSide()) return;
        if (!initialized) { initialized = true; updateUpgrades(); EuNetwork.invalidate(level, worldPosition); }
        long freeUnits = MagnetizerRules.freeUnits(units, capacity);
        ItemStack stack = items.get(DISCHARGE);
        if (freeUnits > 0 && !stack.isEmpty()) {
            long free = freeUnits / MagnetizerRules.UNITS_PER_EU;
            long extracted = EuItemManager.discharge(stack, free, tier, false, true, false);
            if (extracted > 0) {
                units += Math.min(free, extracted) * MagnetizerRules.UNITS_PER_EU;
                energyChanged();
            } else {
                // The original managed discharge slot consumes an entire redstone/energy item,
                // even if its value exceeds the remaining nominal capacity.
                long consumable = EuStorageItemHooks.getConsumableEnergy(stack);
                if (consumable > 0) {
                    stack.shrink(1);
                    if (stack.isEmpty()) items.set(DISCHARGE, ItemStack.EMPTY);
                    units += consumable * MagnetizerRules.UNITS_PER_EU;
                    energyChanged();
                }
            }
        }
        syncActive();
    }
    private void updateUpgrades() {
        int transformers = 0, storage = 0;
        for (int i = UPGRADE_START; i < SLOT_COUNT; i++) {
            ItemStack stack = items.get(i);
            int count = Math.min(64, stack.getCount());
            switch (ContentIdentity.itemPath(stack)) {
                case "transformer_upgrade" -> transformers += count;
                case "energy_storage_upgrade" -> storage += count;
                default -> { }
            }
        }
        // In the reference, removing capacity upgrades does not discard already stored EU.
        capacity = MagnetizerRules.capacity(storage);
        int nextTier = MagnetizerRules.tier(transformers);
        if (nextTier != tier) {
            tier = nextTier;
            if (level != null && !level.isClientSide()) EuNetwork.invalidate(level, worldPosition);
        }
        // Overclocker and redstone inverter are valid upgrades, but neither changes the
        // 2.8.222 fence search (hard-coded 20) or canBoost (energy-only).
    }
    private void energyChanged() { super.setChanged(); syncActive(); }
    @Override public void setChanged() { updateUpgrades(); energyChanged(); }
    private void syncActive() {
        if (level != null && !level.isClientSide() && isMagnetizer(getBlockState())
                && level.getBlockEntity(worldPosition) == this
                && getBlockState().getValue(MachineFacingBlock.ACTIVE) != canBoost())
            level.setBlock(worldPosition, getBlockState().setValue(MachineFacingBlock.ACTIVE, canBoost()), Block.UPDATE_CLIENTS);
    }
    public int comparatorLevel() {
        ItemStack stack = items.get(DISCHARGE);
        return MagnetizerRules.comparator(stack.getCount(), stack.getMaxStackSize());
    }
    @Override public long getEuStored() { return units / MagnetizerRules.UNITS_PER_EU; }
    @Override public long getEuCapacity() { return capacity; }
    @Override public int getSinkTier() { return tier; }
    @Override public int getSourceTier() { return 0; }
    @Override public boolean canInsert(Direction from) { return true; }
    @Override public boolean canExtract(Direction to) { return false; }
    @Override public long extractEu(long amount, Direction to, boolean simulate) { return 0; }
    @Override public double getDemandedEnergy() { return MagnetizerRules.freeUnits(units, capacity) / (double) MagnetizerRules.UNITS_PER_EU; }
    @Override public long insertEu(long amount, Direction from, boolean simulate) {
        long accepted = MagnetizerRules.acceptedEu(amount, units, capacity);
        if (!simulate && accepted > 0) { units += accepted * MagnetizerRules.UNITS_PER_EU; energyChanged(); }
        return accepted;
    }
    public static boolean accepts(int slot, ItemStack stack, int tier) {
        if (slot == DISCHARGE) return EuStorageItemHooks.canDischarge(stack, tier);
        return slot >= UPGRADE_START && slot < SLOT_COUNT && MagnetizerRules.acceptsUpgrade(ContentIdentity.itemPath(stack));
    }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new MagnetizerMenu(MachinePlatform.magnetizerMenuType(), id, inv, this, data);
    }
    @Override public int getContainerSize() { return SLOT_COUNT; }
    @Override public boolean isEmpty() { for (ItemStack stack : items) if (!stack.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int count) {
        ItemStack result = ContainerHelper.removeItem(items, slot, count);
        if (!result.isEmpty()) setChanged();
        return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = ContainerHelper.takeItem(items, slot);
        if (!result.isEmpty()) updateUpgrades();
        return result;
    }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        if (!stack.isEmpty() && stack.getCount() > getMaxStackSize()) stack.setCount(getMaxStackSize());
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this && !isRemoved()
                && player.distanceToSqr(worldPosition.getX()+0.5, worldPosition.getY()+0.5, worldPosition.getZ()+0.5) <= 64.0;
    }
    @Override public void clearContent() { items.clear(); setChanged(); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return accepts(slot, stack, tier); }
    // Original InvSlotDischarge and InvSlotUpgrade both use Access.NONE (GUI-only).
    @Override public int[] getSlotsForFace(Direction side) { return NO_AUTOMATION_SLOTS; }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) { return false; }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return false; }
    protected NonNullList<ItemStack> mutableItems() { return items; }
    protected void saveMagnetizer(CompoundTag tag) { tag.putLong("energy_units", units); }
    protected void loadMagnetizer(CompoundTag tag) {
        // Numeric NBT reads accept the int used by previous patches as well as the new long.
        units = Math.max(0L, Math.min(MagnetizerRules.MAX_STORED_UNITS, tag.getLong("energy_units")));
        updateUpgrades();
        initialized = false;
    }
}
