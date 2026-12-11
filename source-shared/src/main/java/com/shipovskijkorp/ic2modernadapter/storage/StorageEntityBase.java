package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.menu.WideContainerData;
import com.shipovskijkorp.ic2modernadapter.platform.storage.PlatformStorage;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorPortUpgrade;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorPartBlockEntity;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** One authoritative inventory or single-fluid reservoir; loader wrappers are views only. */
public abstract class StorageEntityBase extends BlockEntity implements WorldlyContainer, MenuProvider, com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir {
    public static final String ITEM_KEY = "ic2maStorage";
    private final StorageSpec spec;
    protected final NonNullList<ItemStack> items;
    private final int[] exposedSlots;
    private Fluid fluid = Fluids.EMPTY;
    private CompoundTag variant = new CompoundTag();
    private int amount;

    protected StorageEntityBase(BlockEntityType<?> type, StorageSpec spec, BlockPos pos, BlockState state) {
        super(type, pos, state);
        this.spec = spec;
        items = NonNullList.withSize(spec.slots, ItemStack.EMPTY);
        exposedSlots = spec.box() ? java.util.stream.IntStream.range(0, spec.slots).toArray() : new int[0];
    }
    public StorageSpec spec() { return spec; }
    public Fluid fluid() { return fluid; }
    public int amount() { return amount; }
    public CompoundTag variant() { return variant.copy(); }
    public boolean accepts(Fluid incoming, CompoundTag data) {
        return !isRemoved() && !spec.box() && incoming != null && incoming != Fluids.EMPTY
                && (amount == 0 || fluid == incoming && variant.equals(data));
    }
    public int fill(Fluid incoming, CompoundTag data, int requested, boolean simulate) {
        if (!accepts(incoming, data)) return 0;
        int accepted = spec.fillAmount(amount, requested);
        if (accepted > 0 && !simulate) {
            fluid = incoming; variant = data.copy(); amount += accepted;
        }
        return accepted;
    }
    public int drain(Fluid requested, CompoundTag data, int limit, boolean simulate) {
        if (isRemoved() || amount <= 0 || requested != null && (requested != fluid || !variant.equals(data))) return 0;
        int drained = spec.drainAmount(amount, limit);
        if (!simulate && drained > 0) {
            amount -= drained;
            if (amount == 0) { fluid = Fluids.EMPTY; variant = new CompoundTag(); }
        }
        return drained;
    }
    public int fluidCapacity() { return spec.box() ? 0 : spec.capacity; }
    public Snapshot snapshot() { return new Snapshot(fluid, variant.copy(), amount); }
    public void restore(Snapshot snapshot) {
        fluid = snapshot.fluid(); variant = snapshot.variant().copy(); amount = snapshot.amount();
    }
    /** Only committed changes dirty the chunk; Fabric rollbacks must not notify comparators. */
    public void fluidChanged() {
        setChanged();
    }
    protected void saveFluid(CompoundTag tag) {
        if (amount <= 0 || fluid == Fluids.EMPTY) return;
        tag.putString("FluidName", BuiltInRegistries.FLUID.getKey(fluid).toString());
        tag.putInt("Amount", amount);
        if (!variant.isEmpty()) tag.put("Tag", variant.copy());
    }
    protected void loadFluid(CompoundTag tag) {
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("FluidName"));
        fluid = id == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.getOptional(id).orElse(Fluids.EMPTY);
        amount = fluid == Fluids.EMPTY ? 0 : Math.max(0, Math.min(spec.capacity, tag.getInt("Amount")));
        if (amount == 0) fluid = Fluids.EMPTY;
        variant = amount == 0 ? new CompoundTag() : tag.getCompound("Tag").copy();
    }
    protected abstract void writeContents(CompoundTag tag);
    protected abstract void readContents(CompoundTag tag);
    public ItemStack asItem() {
        ItemStack result = new ItemStack(getBlockState().getBlock());
        if (spec.portable() && (!isEmpty() || amount > 0)) {
            CompoundTag content = new CompoundTag(); writeContents(content);
            CompoundTag data = IC2Stacks.electricData(result); data.put(ITEM_KEY, content);
            IC2Stacks.setElectricData(result, data);
        }
        return result;
    }
    public void restoreItem(ItemStack stack) {
        if (!spec.portable() || !spec.id.equals(IC2Stacks.path(stack))) return;
        readContents(IC2Stacks.electricData(stack).getCompound(ITEM_KEY));
        fluidChanged();
    }
    public void serverTick() {
        if (spec != StorageSpec.TANK || level == null || level.isClientSide()) return;
        for (ItemStack stack : items) {
            ReactorPortUpgrade upgrade = ReactorPartBlockEntity.upgradeSpec(stack);
            if (upgrade == null) continue;
            for (Direction side : Direction.values()) {
                if (!upgrade.allows(side.get3DDataValue()) || !level.hasChunkAt(worldPosition.relative(side))) continue;
                var adjacent = PlatformStorage.fluids(level, worldPosition.relative(side), side.getOpposite());
                var own = PlatformStorage.fluids(level, worldPosition, side);
                if (adjacent == null || own == null) continue;
                if (upgrade.pulling()) adjacent.moveTo(own, f -> true, upgrade.rate(), false);
                else own.moveTo(adjacent, f -> true, upgrade.rate(), false);
            }
        }
    }
    @Override public int getContainerSize() { return items.size(); }
    @Override public boolean isEmpty() { for (ItemStack stack : items) if (!stack.isEmpty()) return false; return true; }
    @Override public ItemStack getItem(int slot) { return slot >= 0 && slot < items.size() ? items.get(slot) : ItemStack.EMPTY; }
    @Override public ItemStack removeItem(int slot, int count) {
        ItemStack result = ContainerHelper.removeItem(items, slot, count);
        if (!result.isEmpty()) setChanged(); return result;
    }
    @Override public ItemStack removeItemNoUpdate(int slot) {
        ItemStack result = ContainerHelper.takeItem(items, slot);
        if (!result.isEmpty()) setChanged(); return result;
    }
    @Override public void setItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= items.size()) return;
        items.set(slot, stack);
        if (stack.getCount() > Math.min(getMaxStackSize(), stack.getMaxStackSize())) stack.setCount(Math.min(getMaxStackSize(), stack.getMaxStackSize()));
        setChanged();
    }
    @Override public void clearContent() { for (int i=0; i<items.size(); i++) items.set(i, ItemStack.EMPTY); setChanged(); }
    @Override public boolean stillValid(Player player) {
        return level != null && !isRemoved() && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX()+.5, worldPosition.getY()+.5, worldPosition.getZ()+.5) <= 64;
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot >= 0 && slot < items.size() && (spec.box() || spec == StorageSpec.TANK && ReactorPartBlockEntity.upgradeSpec(stack) != null);
    }
    @Override public int[] getSlotsForFace(Direction side) { return exposedSlots.clone(); }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) { return spec.box() && canPlaceItem(slot, stack); }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return spec.box() && slot >= 0 && slot < items.size(); }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new StorageMenu(StoragePlatform.type(spec), id, inv, spec, this, new ContainerData() {
            @Override public int get(int index) { return index == 0 ? BuiltInRegistries.FLUID.getId(fluid) : amount; }
            @Override public void set(int index, int value) { }
            @Override public int getCount() { return 2; }
        });
    }
}
