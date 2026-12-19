package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellHandlerLogic;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir;
import com.shipovskijkorp.ic2modernadapter.kinetic.HeatSource;
import com.shipovskijkorp.ic2modernadapter.menu.BlastFurnaceMenu;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacyRecipeRuntime;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineFluidPorts;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineTankView;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineUpgrades;
import java.util.List;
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
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public abstract class AbstractBlastFurnaceBlockEntity extends BlockEntity implements WorldlyContainer, MenuProvider, MachineFluidPorts {
    public static final String PATH = "blast_furnace";
    public static final int INPUT = 0, AIR_INPUT = 1, AIR_OUTPUT = 2, OUTPUT_0 = 3, OUTPUT_1 = 4, UPGRADE_0 = 5;
    public static final int UPGRADE_COUNT = 2, SLOT_COUNT = UPGRADE_0 + UPGRADE_COUNT;
    public static final int REQUIRED_HEAT = BlastFurnaceCycle.REQUIRED_HEAT;
    public static final int AIR_CAPACITY = BlastFurnaceCycle.TANK_CAPACITY;

    private static final int[] AUTOMATION_INPUTS = {INPUT, AIR_INPUT};
    private static final int[] AUTOMATION_OUTPUTS = {OUTPUT_0, OUTPUT_1, AIR_OUTPUT};
    private static final int[] ACCESSIBLE_SLOTS = {INPUT, AIR_INPUT, OUTPUT_0, OUTPUT_1, AIR_OUTPUT};

    private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
    private final BlastFurnaceCycle cycle = new BlastFurnaceCycle();
    private final List<FluidReservoir> airPorts = List.of(new MachineTankView(this, AIR_CAPACITY, true, false,
            Ic2FluidKind.AIR::nativeFluid, () -> cycle.air, (fluid, amount) -> cycle.air = amount,
            fluid -> fluid == Ic2FluidKind.AIR.nativeFluid()));
    private int duration = MachineSpec.BLAST_FURNACE.operationTicks();

    protected AbstractBlastFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public final void serverTick() {
        if (level == null || level.isClientSide() || isRemoved()) return;
        int previousHeat = cycle.heat;
        int previousProgress = cycle.progress;
        int previousAir = cycle.air;
        String previousRecipe = cycle.recipe;

        boolean preheat = MachineUpgrades.redstone(this, UPGRADE_0, UPGRADE_COUNT,
                level.getBestNeighborSignal(worldPosition)) > 0;
        int requested = cycle.heatRequest(!getItem(INPUT).isEmpty(), preheat);
        cycle.updateHeat(requested, drawFrontHeat(requested));

        var recipe = LegacyMachineRecipeRegistry.find(MachineSpec.BLAST_FURNACE, getItem(INPUT));
        ItemStack[] output = recipe == null ? null : planOutputs(recipe);
        if (recipe != null) duration = recipe.durationTicks();
        boolean active = output != null && cycle.hot();
        if (cycle.advance(output == null ? null : recipe.source(), duration, recipe == null ? 0 : recipe.fluidMb())) {
            removeItem(INPUT, recipe.inputCount());
            setItem(OUTPUT_0, output[0]);
            setItem(OUTPUT_1, output[1]);
        }
        drainAirContainer();

        if (previousHeat != cycle.heat || previousProgress != cycle.progress || previousAir != cycle.air
                || !previousRecipe.equals(cycle.recipe)) setChanged();
        BlockState state = getBlockState();
        if (state.getValue(MachineFacingBlock.ACTIVE) != active) {
            level.setBlock(worldPosition, state.setValue(MachineFacingBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
        }
        MachineUpgrades.tick(this, this, PATH, UPGRADE_0, UPGRADE_COUNT,
                AUTOMATION_INPUTS, AUTOMATION_OUTPUTS, slot -> getMaxStackSize(),
                fluid -> fluid == Ic2FluidKind.AIR.nativeFluid(), fluid -> false);
    }

    private int drawFrontHeat(int requested) {
        if (requested <= 0) return 0;
        Direction front = getBlockState().getValue(MachineFacingBlock.FACING);
        BlockPos sourcePos = worldPosition.relative(front);
        if (level.hasChunkAt(sourcePos) && level.getBlockEntity(sourcePos) instanceof HeatSource source) {
            return source.drawHeat(front.getOpposite(), requested, false);
        }
        return 0;
    }

    /** Plan all products before consuming the charge, prioritizing matching stacks over empty slots. */
    private ItemStack[] planOutputs(LegacyMachineRecipeDefinition recipe) {
        ItemStack[] planned = {getItem(OUTPUT_0).copy(), getItem(OUTPUT_1).copy()};
        for (var output : recipe.outputs()) {
            ItemStack stack = LegacyRecipeRuntime.createResult(output.item(), output.count());
            if (!addOutput(planned, stack)) return null;
        }
        return planned;
    }

    static boolean addOutput(ItemStack[] slots, ItemStack stack) {
        int left = stack.getCount();
        for (int i = 0; i < slots.length && left > 0; i++) {
            ItemStack present = slots[i];
            if (present.isEmpty() || !ArmorVersionSupport.same(present, stack)) continue;
            int n = Math.min(left, Math.max(0, present.getMaxStackSize() - present.getCount()));
            present.grow(n);
            left -= n;
        }
        for (int i = 0; i < slots.length && left > 0; i++) {
            if (!slots[i].isEmpty()) continue;
            int n = Math.min(left, stack.getMaxStackSize());
            slots[i] = stack.copyWithCount(n);
            left -= n;
        }
        return left == 0;
    }

    public static boolean acceptsAirContainer(ItemStack stack) {
        var fluid = CannerFluidContainers.drain(stack);
        return fluid != null && fluid.fluid() == Ic2FluidKind.AIR && fluid.amountMb() > 0;
    }

    private void drainAirContainer() {
        int room = AIR_CAPACITY - cycle.air;
        if (room <= 0) return;
        ItemStack stack = getItem(AIR_INPUT);
        var contained = CannerFluidContainers.drain(stack);
        if (contained == null || contained.fluid() != Ic2FluidKind.AIR || contained.amountMb() <= 0) return;
        if (contained.amountMb() > room) {
            if (stack.getCount() != 1 || !FluidCellData.isFluidCell(stack)) return;
            var partial = FluidCellHandlerLogic.drain(stack, Ic2FluidKind.AIR.nativeFluid(), room);
            if (partial.amountMillibuckets() <= 0) return;
            setItem(AIR_INPUT, partial.container());
            cycle.air += partial.amountMillibuckets();
            return;
        }
        ItemStack empty = contained.emptyContainer();
        ItemStack[] output = {getItem(AIR_OUTPUT).copy()};
        if (!empty.isEmpty() && !addOutput(output, empty)) return;
        removeItem(AIR_INPUT, 1);
        setItem(AIR_OUTPUT, output[0]);
        cycle.air += contained.amountMb();
    }

    protected final NonNullList<ItemStack> mutableItems() { return items; }
    protected final void saveCycle(CompoundTag tag) { cycle.save(tag); }
    protected final void loadCycle(CompoundTag tag) { cycle.load(tag); }

    @Override public final List<FluidReservoir> fluidPorts() { return airPorts; }
    @Override public final Component getDisplayName() { return Component.translatable(MachineSpec.BLAST_FURNACE.translationKey()); }
    @Override public final BlastFurnaceMenu createMenu(int id, Inventory inventory, Player player) {
        return new BlastFurnaceMenu(MachinePlatform.menuType(MachineSpec.BLAST_FURNACE), id, inventory, this,
                new ContainerData() {
                    @Override public int getCount() { return BlastFurnaceMenu.DATA_COUNT; }
                    @Override public void set(int index, int value) { }
                    @Override public int get(int index) {
                        return switch (index) {
                            case BlastFurnaceMenu.HEAT -> cycle.heat;
                            case BlastFurnaceMenu.AIR -> cycle.air;
                            case BlastFurnaceMenu.PROGRESS -> cycle.progress;
                            case BlastFurnaceMenu.DURATION -> duration;
                            default -> 0;
                        };
                    }
                });
    }

    @Override public final int getContainerSize() { return items.size(); }
    @Override public final boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public final ItemStack getItem(int slot) { return items.get(slot); }
    @Override public final ItemStack removeItem(int slot, int count) {
        ItemStack removed = ContainerHelper.removeItem(items, slot, count);
        if (!removed.isEmpty()) setChanged();
        return removed;
    }
    @Override public final ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public final void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty() && stack.getCount() > stack.getMaxStackSize()) stack.setCount(stack.getMaxStackSize());
        items.set(slot, stack);
        setChanged();
    }
    @Override public final void clearContent() { items.clear(); setChanged(); }
    @Override public final boolean stillValid(Player player) {
        return level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX() + 0.5D, worldPosition.getY() + 0.5D, worldPosition.getZ() + 0.5D) <= 64.0D;
    }
    @Override public final boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) return false;
        return switch (slot) {
            case INPUT -> LegacyMachineRecipeRegistry.isInput(MachineSpec.BLAST_FURNACE, stack);
            case AIR_INPUT -> acceptsAirContainer(stack);
            case UPGRADE_0, UPGRADE_0 + 1 -> MachineUpgrades.accepts(PATH, stack);
            default -> false;
        };
    }
    @Override public final int[] getSlotsForFace(Direction side) { return ACCESSIBLE_SLOTS.clone(); }
    @Override public final boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return (slot == INPUT || slot == AIR_INPUT) && canPlaceItem(slot, stack);
    }
    @Override public final boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == OUTPUT_0 || slot == OUTPUT_1 || slot == AIR_OUTPUT;
    }
}
