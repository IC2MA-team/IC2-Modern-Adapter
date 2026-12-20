package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorMenu;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.power.HeatTransferRates;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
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
import java.util.List;
import java.util.stream.IntStream;

/** Server-authoritative nuclear reactor with native IC2MA EU routing and saved inventory. */
public abstract class ReactorBlockEntityBase extends BlockEntity implements WorldlyContainer, MenuProvider, IEuEnergyStorage {
    public static final int COLD_IN = 54, HOT_IN = 55, COLD_OUT = 56, HOT_OUT = 57;
    public static final int SIZE = 58, DATA_COUNT = 10, TANK_CAPACITY = 10000, TIER = 5;
    private final NonNullList<ItemStack> items = NonNullList.withSize(SIZE, ItemStack.EMPTY);
    private int heat, maxHeat = 10000, columns = 3, ticker, emittedHu, heatRemainder;
    private float output;
    private final ReactorPulseBudget pulseBudget = new ReactorPulseBudget();
    private boolean fluidMode, meltdownBlocked;
    private Ic2FluidKind cold = Ic2FluidKind.EMPTY, hot = Ic2FluidKind.EMPTY;
    private int coldAmount, hotAmount;
    private final ContainerData data = new ContainerData() {
        @Override public int get(int index) {
            return switch (index) {
                case 0 -> columns; case 1 -> heat; case 2 -> maxHeat; case 3 -> Math.round(output);
                case 4 -> fluidMode ? 1 : 0; case 5 -> coldAmount; case 6 -> hotAmount; case 7 -> emittedHu; case 8 -> cold.ordinal(); case 9 -> hot.ordinal(); default -> 0;
            };
        }
        @Override public void set(int index, int value) { }
        @Override public int getCount() { return DATA_COUNT; }
    };
    protected ReactorBlockEntityBase(BlockEntityType<?> type, BlockPos pos, BlockState state) { super(type, pos, state); }
    protected abstract MenuType<?> reactorMenuType();
    public void serverTick() {
        Level level = getLevel();
        if (!(level instanceof ServerLevel server)) return;
        if (!ReactorStructure.vesselChunksLoaded(level, worldPosition)) {
            pauseOutput();
            // Revalidate the vessel immediately when all surrounding chunks are available again.
            ticker = 0; fluidMode = false;
            return;
        }
        List<BlockPos> chambers = ReactorStructure.chambers(level, worldPosition);
        int newWidth = 3 + chambers.size();
        if (newWidth != columns) {
            columns = newWidth;
            ejectUnavailable();
            // A detached chamber must not continue supplying its old layout's energy or fluids.
            output = 0; pulseBudget.reset();
            if (columns != 9) fluidMode = false;
            EuNetwork.invalidate(level); refreshConnections(chambers);
            setChanged();
        }
        if (ticker++ % ReactorCycle.PERIOD == 0) {
            boolean newMode = columns == 9 && ReactorStructure.shell(level, worldPosition) && !ReactorStructure.overlaps(level, worldPosition);
            if (newMode != fluidMode) {
                fluidMode = newMode;
                EuNetwork.invalidate(level); refreshConnections(chambers);
            }
            // Liquid mode only needs the casing footprint. Keep the larger
            // legacy loaded-area requirement for uncovered/electric operation.
            if (!fluidMode && !ReactorStructure.electricChunksLoaded(level, worldPosition)) {
                pauseOutput();
                return;
            }
            ejectUnavailable();
            boolean running = hasOperatingSignal(level, worldPosition);
            for (BlockPos chamber : chambers) running |= hasOperatingSignal(level, chamber);
            if (fluidMode) {
                for (int x=-2;x<=2;x++) for (int y=-2;y<=2;y++) for (int z=-2;z<=2;z++) {
                    if (Math.max(Math.max(Math.abs(x),Math.abs(y)),Math.abs(z)) != 2) continue;
                    BlockPos p = worldPosition.offset(x,y,z);
                    if (ReactorStructure.kind(level.getBlockState(p)) == ReactorStructure.Kind.REDSTONE_PORT) running |= hasOperatingSignal(level, p);
                }
            }
            running &= !meltdownBlocked;
            ReactorCycle.Cell[] grid = new ReactorCycle.Cell[ReactorCycle.SLOTS];
            for (int i=0;i<grid.length;i++) grid[i] = ReactorStacks.cell(items.get(i));
            ReactorCycle.Result result = new ReactorCycle(grid, columns, heat, running, fluidMode).run();
            for (int i=0;i<grid.length;i++) items.set(i, ReactorStacks.apply(items.get(i), grid[i]));
            heat = Math.max(0, result.heat()); maxHeat = result.maxHeat(); output = result.euPerTick();
            emittedHu = 0;
            if (fluidMode) { processContainers(); convertHeat(result.emittedHeat()); }
            if (heat >= maxHeat) {
                output = 0; pulseBudget.reset(); setChanged();
                if (!meltdownBlocked) {
                    meltdownBlocked = true;
                    setChanged();
                    ReactorMeltdown.detonate(server, this, chambers, Math.min(ReactorBlast.LIMIT, ReactorCycle.explosionPower(grid, result.effectModifier())));
                }
                return;
            }
            meltdownBlocked = false;
            ReactorThermalEffects.apply(server, worldPosition, heat, maxHeat, result.effectModifier());
            BlockState state = getBlockState();
            boolean active = heat >= 1000 || result.generating();
            if (state.getValue(MachineFacingBlock.ACTIVE) != active) level.setBlock(worldPosition, state.setValue(MachineFacingBlock.ACTIVE, active), 3);
            setChanged();
        }
        ReactorThermalEffects.particles(server, worldPosition, chambers, heat);
        if (!fluidMode) {
            if (!ReactorStructure.electricChunksLoaded(level, worldPosition)) {
                pauseOutput();
                return;
            }
            // No persistent energy storage: unused generation is lost at the end of each tick.
            pulseBudget.begin(output, EuUtil.powerFromTier(TIER));
            routeFrom(worldPosition);
            for (BlockPos chamber : chambers) if (pulseBudget.offered() > 0) routeFrom(chamber);
            pulseBudget.finish();
        } else { pulseBudget.reset(); }
    }
    private void pauseOutput() { output = 0; emittedHu = 0; pulseBudget.reset(); }
    private boolean hasOperatingSignal(Level level, BlockPos pos) {
        return fluidMode ? ReactorStructure.hasLoadedNeighborSignal(level, pos) : level.hasNeighborSignal(pos);
    }
    private void routeFrom(BlockPos pos) {
        for (Direction side : Direction.values()) {
            if (pulseBudget.offered() <= 0) return;
            EuNetwork.route(level, pos, this, side, pulseBudget.offered());
        }
    }
    private void refreshConnections(List<BlockPos> chambers) {
        level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
        for (BlockPos pos : chambers) level.updateNeighborsAt(pos, level.getBlockState(pos).getBlock());
    }
    private void ejectUnavailable() {
        for (int i=0;i<ReactorCycle.SLOTS;i++) {
            ItemStack stack = items.get(i);
            if (stack.isEmpty()) continue;
            if (i % 9 >= columns || !ReactorStacks.canRemain(stack)) {
                items.set(i, ItemStack.EMPTY);
                Containers.dropItemStack(level, worldPosition.getX()+.5, worldPosition.getY()+.5, worldPosition.getZ()+.5, stack);
            }
        }
    }
    public static boolean coldFluid(Ic2FluidKind kind) { return kind == Ic2FluidKind.COOLANT || kind == Ic2FluidKind.WATER; }
    private static Ic2FluidKind heated(Ic2FluidKind kind) { return kind == Ic2FluidKind.COOLANT ? Ic2FluidKind.HOT_COOLANT : Ic2FluidKind.HOT_WATER; }
    public int fillCold(Ic2FluidKind kind, int amount, boolean simulate) {
        if (!fluidMode() || !coldFluid(kind) || amount <= 0 || (coldAmount > 0 && cold != kind)) return 0;
        int accepted = Math.min(amount, TANK_CAPACITY - coldAmount);
        if (!simulate && accepted > 0) { cold = kind; coldAmount += accepted; setChanged(); }
        return accepted;
    }
    public int drainHot(Ic2FluidKind kind, int amount, boolean simulate) {
        if (!fluidMode() || kind != hot || amount <= 0) return 0;
        int drained = Math.min(amount, hotAmount);
        if (!simulate && drained > 0) { hotAmount -= drained; if (hotAmount == 0) hot = Ic2FluidKind.EMPTY; setChanged(); }
        return drained;
    }
    public void restoreHot(Ic2FluidKind kind, int amount) {
        if (amount > 0 && (hotAmount == 0 || hot == kind)) {
            hot = kind; hotAmount = Math.min(TANK_CAPACITY, hotAmount + amount); setChanged();
        }
    }
    public record TankSnapshot(Ic2FluidKind cold, int coldAmount, Ic2FluidKind hot, int hotAmount) {}
    public TankSnapshot tankSnapshot() { return new TankSnapshot(cold, coldAmount, hot, hotAmount); }
    public void restoreTanks(TankSnapshot snapshot) {
        cold = snapshot.cold(); coldAmount = snapshot.coldAmount(); hot = snapshot.hot(); hotAmount = snapshot.hotAmount(); setChanged();
    }
    public Ic2FluidKind coldKind() { return cold; }
    public Ic2FluidKind hotKind() { return hot; }
    public int coldAmount() { return coldAmount; }
    public int hotAmount() { return hotAmount; }
    public boolean fluidMode() { return fluidMode && ReactorStructure.vesselChunksLoaded(level, worldPosition); }
    public static boolean canFillHotContainer(ItemStack stack, Ic2FluidKind fluid) {
        return ReactorFluidContainers.acceptsHotContainer(stack, fluid);
    }

    public static int slotLimit(int slot) { return slot < ReactorCycle.SLOTS ? 1 : 64; }

    private boolean canOutputContainer(int slot, ItemStack result) {
        if (result.isEmpty()) return false;
        ItemStack existing = items.get(slot);
        if (existing.isEmpty()) return result.getCount() <= Math.min(slotLimit(slot), result.getMaxStackSize());
        return ArmorVersionSupport.same(existing, result)
                && existing.getCount() + result.getCount() <= Math.min(slotLimit(slot), existing.getMaxStackSize());
    }

    private void commitContainer(int input, int output, ReactorFluidContainers.Transfer transfer) {
        if (transfer.inPlace()) {
            items.set(input, transfer.container());
        } else {
            items.get(input).shrink(1);
            ItemStack existing = items.get(output);
            if (existing.isEmpty()) items.set(output, transfer.container());
            else existing.grow(transfer.container().getCount());
        }
    }

    private void processContainers() {
        var incoming = ReactorFluidContainers.emptyInto(items.get(COLD_IN), cold, TANK_CAPACITY - coldAmount);
        if (incoming != null && (incoming.inPlace() || canOutputContainer(COLD_OUT, incoming.container()))
                && fillCold(incoming.fluid(), incoming.amount(), true) == incoming.amount()) {
            fillCold(incoming.fluid(), incoming.amount(), false);
            commitContainer(COLD_IN, COLD_OUT, incoming);
        }

        var outgoing = ReactorFluidContainers.fillFrom(items.get(HOT_IN), hot, hotAmount);
        if (outgoing != null && (outgoing.inPlace() || canOutputContainer(HOT_OUT, outgoing.container()))
                && drainHot(outgoing.fluid(), outgoing.amount(), true) == outgoing.amount()) {
            drainHot(outgoing.fluid(), outgoing.amount(), false);
            commitContainer(HOT_IN, HOT_OUT, outgoing);
        }
    }

    private static int huPerHeat() {
        return (int) Math.round(ReactorHeatConversion.BASE_HU_PER_HEAT * GeneralConfig.number(
                "balance/energy/FluidReactor/outputModifier", 1, 0, 100));
    }

    private void convertHeat(int vented) {
        boolean compatible = coldFluid(cold) && (hotAmount == 0 || hot == heated(cold));
        int cost = cold == Ic2FluidKind.COOLANT ? HeatTransferRates.hotCoolantHuPerMb() : HeatTransferRates.hotWaterHuPerMb();
        var converted = ReactorHeatConversion.convert(vented, heatRemainder,
                compatible ? coldAmount : 0, TANK_CAPACITY - hotAmount, cost, huPerHeat());
        if (converted.consumedMb() > 0) {
            hot = heated(cold); hotAmount += converted.consumedMb(); coldAmount -= converted.consumedMb();
            if (coldAmount == 0) cold = Ic2FluidKind.EMPTY;
        }
        emittedHu = converted.emittedHu();
        heat += converted.returnedHeat();
        heatRemainder = converted.remainderHu();
    }
    @Override public long getEuStored() { return pulseBudget.offered(); }
    @Override public long getEuCapacity() { return 0; }
    @Override public int getSinkTier() { return 0; }
    @Override public int getSourceTier() { return TIER; }
    @Override public long insertEu(long amount, Direction side, boolean simulate) { return 0; }
    @Override public long extractEu(long amount, Direction side, boolean simulate) {
        return fluidMode ? 0 : pulseBudget.draw(amount, simulate);
    }
    @Override public boolean canInsert(Direction side) { return false; }
    @Override public boolean canExtract(Direction side) { return !fluidMode; }
    @Override public double getOfferedEnergy() { return fluidMode ? 0 : output; }
    @Override public Component getDisplayName() { return Component.translatable("ic2ma.te.nuclear_reactor"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new ReactorMenu(reactorMenuType(), id, inv, this, data); }
    @Override public int getContainerSize() { return SIZE; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot,int amount) { ItemStack result = ContainerHelper.removeItem(items, slot, amount); if (!result.isEmpty()) setChanged(); return result; }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        if (!stack.isEmpty()) stack.setCount(Math.min(Math.min(slotLimit(slot), stack.getMaxStackSize()), stack.getCount()));
        items.set(slot, stack); setChanged();
    }
    @Override public int getMaxStackSize() { return 1; }
    @Override public boolean stillValid(Player player) { return level != null && level.getBlockEntity(worldPosition) == this && player.distanceToSqr(worldPosition.getX()+.5, worldPosition.getY()+.5, worldPosition.getZ()+.5) <= 64; }
    @Override public void clearContent() { for (int i=0;i<items.size();i++) items.set(i,ItemStack.EMPTY); setChanged(); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot < 0 || slot >= SIZE || stack.isEmpty()) return false;
        if (slot < 54) return slot % 9 < columns && ReactorStacks.valid(stack,fluidMode);
        if (!fluidMode) return false;
        if (slot == COLD_IN) { var drain = CannerFluidContainers.drain(stack); return drain != null && coldFluid(drain.fluid()); }
        return slot == HOT_IN && canFillHotContainer(stack, hot);
    }
    @Override public int[] getSlotsForFace(Direction side) {
        return IntStream.range(0, fluidMode ? SIZE : ReactorCycle.SLOTS)
                .filter(i -> i >= ReactorCycle.SLOTS || i % ReactorCycle.COLS < columns).toArray();
    }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction side) {
        return canPlaceItem(slot, stack);
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (slot < 0 || slot >= SIZE) return false;
        if (slot < ReactorCycle.SLOTS) return slot % ReactorCycle.COLS < columns;
        return fluidMode && (slot == COLD_OUT || slot == HOT_OUT);
    }
    protected NonNullList<ItemStack> mutableItems() { return items; }
    protected void saveReactorState(CompoundTag tag) {
        tag.putInt("heat",heat); tag.putInt("maxHeat",maxHeat); tag.putInt("columns",columns);
        tag.putInt("coldAmount",coldAmount); tag.putInt("hotAmount",hotAmount); tag.putString("cold",cold.key()); tag.putString("hot",hot.key());
        tag.putInt("cycle",Math.floorMod(ticker,20));
        tag.putInt("heatRemainder", heatRemainder);
        tag.putBoolean("meltdownBlocked", meltdownBlocked);
    }
    protected void loadReactorState(CompoundTag tag) {
        heat = Math.max(0,tag.getInt("heat")); maxHeat = Math.max(10000,tag.getInt("maxHeat")); columns = Math.max(3,Math.min(9,tag.getInt("columns")));
        cold = Ic2FluidKind.byKey(tag.getString("cold")); hot = Ic2FluidKind.byKey(tag.getString("hot"));
        coldAmount = coldFluid(cold) ? Math.max(0,Math.min(TANK_CAPACITY,tag.getInt("coldAmount"))) : 0;
        hotAmount = hot == Ic2FluidKind.HOT_WATER || hot == Ic2FluidKind.HOT_COOLANT ? Math.max(0,Math.min(TANK_CAPACITY,tag.getInt("hotAmount"))) : 0;
        if (coldAmount == 0) cold = Ic2FluidKind.EMPTY; if (hotAmount == 0) hot = Ic2FluidKind.EMPTY;
        heatRemainder = Math.max(0, Math.min(huPerHeat() - 1, tag.getInt("heatRemainder")));
        meltdownBlocked = tag.getBoolean("meltdownBlocked");
        // Re-evaluate the multiblock before enabling power or tank access.
        ticker = 0; output = 0; pulseBudget.reset(); fluidMode = false;
    }
}
