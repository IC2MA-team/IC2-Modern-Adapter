package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir;
import com.shipovskijkorp.ic2modernadapter.menu.BottlerMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

public abstract class AbstractFluidBottlerBlockEntity extends AbstractContainerProcessingMachine implements FluidReservoir {
    public static final int SLOT_DRAIN = SLOT_INPUT, SLOT_FILL = SLOT_COUNT, BOTTLER_SLOT_COUNT = SLOT_COUNT + 1;
    public static final int CAPACITY_MB = 8000;
    private Fluid fluid = Fluids.EMPTY;
    private CompoundTag variant = new CompoundTag();
    private int amount;
    protected AbstractFluidBottlerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, MachineSpec.FLUID_BOTTLER, pos, state, BOTTLER_SLOT_COUNT);
    }
    @Override protected boolean supportsFluidUpgrades() { return true; }
    @Override protected int[] processingInputs() { return new int[]{SLOT_DRAIN, SLOT_FILL}; }
    @Override public Fluid fluid() { return fluid; }
    @Override public CompoundTag variant() { return variant.copy(); }
    @Override public int amount() { return amount; }
    @Override public int fluidCapacity() { return CAPACITY_MB; }
    @Override public int fill(Fluid incoming, CompoundTag data, int requested, boolean simulate) {
        if (isRemoved() || incoming == null || incoming == Fluids.EMPTY || requested <= 0
                || amount > 0 && (incoming != fluid || !variant.equals(data))) return 0;
        int accepted = Math.min(requested, CAPACITY_MB - amount);
        if (!simulate && accepted > 0) { fluid = incoming; variant = data.copy(); amount += accepted; }
        return accepted;
    }
    @Override public int drain(Fluid requested, CompoundTag data, int max, boolean simulate) {
        if (isRemoved() || max <= 0 || amount <= 0 || requested != null && (requested != fluid || !variant.equals(data))) return 0;
        int drained = Math.min(max, amount);
        if (!simulate) {
            amount -= drained;
            if (amount == 0) { fluid = Fluids.EMPTY; variant = new CompoundTag(); }
        }
        return drained;
    }
    @Override public Snapshot snapshot() { return new Snapshot(fluid, variant.copy(), amount); }
    @Override public void restore(Snapshot state) { fluid = state.fluid(); variant = state.variant().copy(); amount = state.amount(); }
    @Override public void fluidChanged() { setChanged(); }
    @Override protected Runnable planOperation() {
        ItemStack input = getItem(SLOT_DRAIN);
        BottlerTransfer transfer = BottlerItemAccess.drain(input, amount == 0 ? null : fluid, variant);
        // The original checks the complete drain operation against the remaining tank space.
        if (transfer != null && fill(transfer.fluid(),transfer.variant(),transfer.amount(),true) == transfer.amount()) {
            Runnable plan = plan(SLOT_DRAIN, input, transfer, true);
            if (plan != null) return plan;
        }
        input = getItem(SLOT_FILL);
        transfer = BottlerItemAccess.fill(input, fluid, variant, amount);
        return transfer == null ? null : plan(SLOT_FILL, input, transfer, false);
    }
    private Runnable plan(int slot, ItemStack input, BottlerTransfer transfer, boolean draining) {
        ItemStack result = transfer.result();
        boolean moveToOutput = transfer.finished() || result.isEmpty();
        if (!BottlerRules.canProcess(input.getCount(), result.getCount(), moveToOutput, outputFits(result), transfer.amount())) return null;
        return () -> {
            if (draining) fill(transfer.fluid(), transfer.variant(), transfer.amount(), false);
            else drain(transfer.fluid(), transfer.variant(), transfer.amount(), false);
            if (moveToOutput) { input.shrink(1); putOutput(result); }
            else setItem(slot,result);
            fluidChanged();
        };
    }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == SLOT_DRAIN) return BottlerItemAccess.drain(stack, amount == 0 ? null : fluid, variant) != null;
        if (slot == SLOT_FILL) return amount == 0 ? BottlerItemAccess.canFill(stack)
                : BottlerItemAccess.fill(stack,fluid,variant,Integer.MAX_VALUE) != null;
        return super.canPlaceItem(slot,stack);
    }
    @Override public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) return new int[]{SLOT_DRAIN};
        if (side == Direction.DOWN) return new int[]{SLOT_FILL,SLOT_OUTPUT};
        return new int[]{SLOT_DRAIN,SLOT_FILL,SLOT_OUTPUT,SLOT_DISCHARGE};
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) { return slot == SLOT_OUTPUT; }
    @Override protected int getExtraDataCount() { return 2; }
    @Override protected int getExtraData(int index) { return index == 0 ? amount : BuiltInRegistries.FLUID.getId(fluid); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new BottlerMenu(machineMenuType(),id,inv,this,menuData());
    }
    protected final void saveBottlerState(CompoundTag tag) {
        saveMachineState(tag);
        if (amount > 0) {
            tag.putString("fluid",BuiltInRegistries.FLUID.getKey(fluid).toString());
            tag.putInt("fluidAmount",amount);
            tag.put("fluidVariant",variant.copy());
        }
    }
    protected final void loadBottlerState(CompoundTag tag) {
        loadMachineState(tag);
        ResourceLocation id = ResourceLocation.tryParse(tag.getString("fluid"));
        fluid = id == null ? Fluids.EMPTY : BuiltInRegistries.FLUID.getOptional(id).orElse(Fluids.EMPTY);
        amount = fluid == Fluids.EMPTY ? 0 : Math.max(0,Math.min(CAPACITY_MB,tag.getInt("fluidAmount")));
        if (amount == 0) fluid = Fluids.EMPTY;
        variant = amount == 0 ? new CompoundTag() : tag.getCompound("fluidVariant").copy();
    }
}
