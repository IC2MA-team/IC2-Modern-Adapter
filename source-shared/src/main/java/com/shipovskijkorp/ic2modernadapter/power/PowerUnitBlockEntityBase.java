package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.platform.item.PlatformFuel;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Items;
import com.shipovskijkorp.ic2modernadapter.menu.PowerUnitMenu;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Simulation uses native IDs, mB and the existing EU packet network, independent of loader. */
public abstract class PowerUnitBlockEntityBase extends BlockEntity implements IEuEnergyStorage, WorldlyContainer, MenuProvider {
    public static final int REDSTONE = 0, STEP_DOWN = 1, STEP_UP = 2;
    private final PowerUnitSpec spec;
    private final NonNullList<ItemStack> items;
    private long energy;
    private double fraction;
    private int mode = REDSTONE;
    private int fuelEu, fuelRate = 32, waterTicks, waterRate;
    private Fluid tankFluid = Fluids.EMPTY;
    private int tankAmount;
    private double environment;
    private long environmentPeriod = Long.MIN_VALUE;
    private double production;
    private long obstructionPeriod = Long.MIN_VALUE;
    private int obstacles;
    public static final int DATA_COUNT = 8;

    protected PowerUnitBlockEntityBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        spec = java.util.Objects.requireNonNull(PowerUnitSpec.from(state));
        items = NonNullList.withSize(spec.slots, ItemStack.EMPTY);
    }
    public final PowerUnitSpec spec() { return spec; }
    public final Fluid tankFluid() { return tankFluid; }
    public final int tankAmount() { return tankAmount; }
    public record TankSnapshot(Fluid fluid, int amount) {}
    public final TankSnapshot tankSnapshot() { return new TankSnapshot(tankFluid, tankAmount); }
    public final void restoreTank(TankSnapshot snapshot) { tankFluid = snapshot.fluid(); tankAmount = snapshot.amount(); }
    public final int fill(Fluid fluid, int amount, boolean simulate) {
        if (isRemoved() || amount <= 0 || PowerFuel.forFluid(spec, fluid) == null || (tankAmount > 0 && tankFluid != fluid)) return 0;
        int accepted = Math.min(amount, spec.tankCapacity - tankAmount);
        if (!simulate && accepted > 0) { tankFluid = fluid; tankAmount += accepted; setChanged(); }
        return accepted;
    }
    private void consumeFluid(int amount) {
        tankAmount -= amount;
        if (tankAmount == 0) tankFluid = Fluids.EMPTY;
    }
    private record ContainerFuel(Fluid fluid, int amount, ItemStack remainder) {}
    private static ContainerFuel containerFuel(ItemStack stack) {
        var result = CannerFluidContainers.drain(stack);
        if (result == null) {
            // Standard buckets from other mods can supply the original external fuel types.
            if (stack.getItem() instanceof BucketItem) {
                for (Fluid fluid : BuiltInRegistries.FLUID) {
                    if (fluid != Fluids.EMPTY && fluid.defaultFluidState().isSource() && fluid.getBucket() == stack.getItem())
                        return new ContainerFuel(fluid, 1000, new ItemStack(Items.BUCKET));
                }
            }
            return null;
        }
        if (result.amountMb() <= 0) return null;
        var kind = result.fluid();
        Fluid fluid = switch (kind) {
            case WATER -> Fluids.WATER;
            case LAVA -> Fluids.LAVA;
            case EMPTY -> Fluids.EMPTY;
            default -> BuiltInRegistries.FLUID.get(ResourceLocation.tryParse("ic2ma:" + kind.key()));
        };
        return new ContainerFuel(fluid, result.amountMb(), result.emptyContainer());
    }
    private void fillFromContainer() {
        ContainerFuel fuel = containerFuel(items.get(1));
        if (fuel == null || fill(fuel.fluid, fuel.amount, true) != fuel.amount) return;
        ItemStack output = items.get(2), remainder = fuel.remainder;
        if (!remainder.isEmpty() && !output.isEmpty() && (!ArmorVersionSupport.same(output, remainder)
                || output.getCount() + remainder.getCount() > output.getMaxStackSize())) return;
        if (fill(fuel.fluid, fuel.amount, false) != fuel.amount) return;
        items.get(1).shrink(1);
        if (output.isEmpty()) items.set(2, remainder.copy()); else if (!remainder.isEmpty()) output.grow(remainder.getCount());
        setChanged();
    }
    public final void serverTick() {
        Level level = getLevel();
        if (level == null || level.isClientSide() || isRemoved()) return;
        if (spec.transformer()) {
            updateDirection();
            emit(stepUp() ? 1 : 4);
            return;
        }
        if (spec == PowerUnitSpec.CREATIVE) { emit(10); return; }
        long accepted = EuItemManager.charge(items.get(0), energy, 1, false, false);
        if (accepted > 0) { energy -= Math.min(energy, accepted); setChanged(); }
        // The environmental indicators must remain accurate even when the EU buffer is full.
        if (spec == PowerUnitSpec.SOLAR) solar(level);
        if (spec == PowerUnitSpec.WIND) wind(level);
        double generated = energy >= spec.capacity ? 0 : switch (spec) {
            case GEO -> geothermal();
            case SEMIFLUID -> semifluid();
            case RT -> radioisotope();
            case SOLAR -> environment;
            case WATER -> water(level);
            case WIND -> environment;
            default -> 0;
        };
        production = generated;
        if (generated > 0) {
            double stored = Math.min(spec.capacity, energy + fraction + generated);
            energy = (long) stored;
            fraction = stored - energy;
            setChanged();
        }
        setActive(generated > 0);
        emit(1);
        // Container processing follows the production cycle, matching the original tick order.
        if (spec.fluidFuel()) fillFromContainer();
    }
    private double geothermal() {
        if (spec.capacity - energy < 20 || tankAmount < 2) return 0;
        consumeFluid(2);
        setChanged();
        return 20;
    }
    private double semifluid() {
        // Do not mix pending EU from two fuels at different production rates.
        PowerFuel property = PowerFuel.forFluid(spec, tankFluid);
        if (fuelEu < fuelRate && property != null && tankAmount > 0
                && (fuelEu == 0 || fuelRate == property.rate())
                && spec.capacity - energy >= property.rate()) {
            int needed = Math.max(1, (property.rate() + property.energyPerMb() - 1) / property.energyPerMb());
            int amount = Math.min(needed, tankAmount);
            consumeFluid(amount);
            fuelEu += amount * property.energyPerMb();
            fuelRate = property.rate();
            setChanged();
        }
        if (fuelEu <= 0 || spec.capacity - energy < fuelRate) return 0;
        int made = Math.min(fuelRate, fuelEu);
        fuelEu -= made;
        setChanged();
        return made;
    }
    private double radioisotope() {
        int count = 0;
        for (int i = 1; i < items.size(); i++) if (isPellet(items.get(i))) count++;
        return count == 0 ? 0 : 1 << (count - 1);
    }
    private boolean refreshEnvironment(Level level) {
        long period = (level.getGameTime() + (worldPosition.asLong() & 127)) / 128;
        if (period == environmentPeriod) return false;
        environmentPeriod = period;
        return true;
    }
    private double solar(Level level) {
        if (refreshEnvironment(level)) {
            BlockPos above = worldPosition.above();
            double sun = Math.max(0, Math.min(1, Math.cos(level.getTimeOfDay(1.0F) * Math.PI * 2) * 2 + 0.2));
            if (!level.dimensionType().hasSkyLight()) sun = 0;
            var biome = level.getBiome(above);
            if (!biome.is(Biomes.DESERT) && !biome.is(Biomes.BEACH)) {
                sun *= 1 - level.getRainLevel(1.0F) * 5 / 16;
                sun *= 1 - level.getThunderLevel(1.0F) * 5 / 16;
            }
            environment = sun * level.getBrightness(LightLayer.SKY, above) / 15;
        }
        return environment;
    }
    private double water(Level level) {
        if (waterTicks <= 1500) {
            ItemStack stack = items.get(1);
            ContainerFuel fuel = containerFuel(stack);
            if (fuel != null && fuel.fluid == Fluids.WATER && fuel.amount == 1000 && stack.getCount() == 1) {
                waterTicks += 500;
                ItemStack remainder = PlatformFuel.craftingRemainder(stack);
                waterRate = remainder.isEmpty() ? 2 : 1;
                items.set(1, remainder.copy());
                setChanged();
            }
        }
        if (waterTicks > 0) { waterTicks--; setChanged(); return waterRate; }
        if (refreshEnvironment(level)) {
            int count = 0;
            for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-1,-1,-1), worldPosition.offset(1,1,1))) {
                if (!p.equals(worldPosition) && level.getFluidState(p).is(FluidTags.WATER)) count++;
            }
            environment = count / 100.0;
        }
        return environment;
    }
    private double wind(Level level) {
        if (refreshEnvironment(level)) {
            long period = (level.getGameTime() + (worldPosition.asLong() & 127)) / 1024;
            if (obstructionPeriod != period) {
                obstructionPeriod = period;
                obstacles = 0;
                for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-4,-2,-4), worldPosition.offset(4,4,4))) {
                    if (!p.equals(worldPosition) && !level.getBlockState(p).isAir()) obstacles++;
                }
            }
            environment = 0.1 * WindField.sample(level, worldPosition.getY()) * Math.max(0, 1 - obstacles / 567.0);
        }
        return environment;
    }
    private boolean stepUp() {
        if (!spec.transformer()) return false;
        return mode == STEP_UP || (mode == REDSTONE && level != null && level.hasNeighborSignal(worldPosition));
    }
    private Direction facing() { return getBlockState().getValue(MachineFacingBlock.FACING); }
    private void updateDirection() {
        if (getBlockState().getValue(MachineFacingBlock.ACTIVE) != stepUp()) {
            setActive(stepUp());
            EuNetwork.invalidate(level, worldPosition);
        }
    }
    public final void setMode(int value) {
        if (!spec.transformer() || value < REDSTONE || value > STEP_UP) return;
        mode = value;
        if (level != null && !level.isClientSide()) updateDirection();
        setChanged();
    }
    public final void refreshNetwork() {
        if (spec.transformer() && level != null && !level.isClientSide() && !isRemoved()) {
            updateDirection();
            EuNetwork.invalidate(level,worldPosition);
        }
    }
    private void setActive(boolean active) {
        BlockState state = getBlockState();
        if (state.getValue(MachineFacingBlock.ACTIVE) != active) level.setBlock(worldPosition, state.setValue(MachineFacingBlock.ACTIVE, active), 3);
    }
    private void emit(int packets) {
        long packet = EuUtil.powerFromTier(getSourceTier());
        for (int i = 0; i < packets; i++) {
            long available = getEuStored();
            if (available <= 0 || (spec.transformer() && available < packet)) break;
            long budget = Math.min(available, packet);
            long spent = 0;
            // Exactly one packet budget across all output faces, not one packet per face.
            for (Direction side : Direction.values()) {
                if (!canExtract(side)) continue;
                spent += EuNetwork.route(level, worldPosition, this, side, budget - spent);
                if (spent >= budget || (spec.transformer() && spent > 0)) break;
            }
            if (spent == 0) break;
        }
    }
    @Override public long getEuStored() { return spec == PowerUnitSpec.CREATIVE ? spec.capacity : energy; }
    @Override public long getEuCapacity() { return spec.capacity; }
    @Override public int getSinkTier() { return spec.transformer() ? spec.lowTier + (stepUp() ? 0 : 1) : 0; }
    @Override public int getSourceTier() { return spec.transformer() ? spec.lowTier + (stepUp() ? 1 : 0) : 1; }
    @Override public boolean canInsert(Direction side) { return spec.transformer() && side != null && (stepUp() != (side == facing())); }
    @Override public boolean canExtract(Direction side) { return side != null && (!spec.transformer() || (stepUp() == (side == facing()))); }
    @Override public boolean isFullEnergyOutput() { return spec.transformer(); }
    @Override public boolean sendMultipleEnergyPackets() { return spec.transformer() || spec == PowerUnitSpec.CREATIVE; }
    @Override public int getMaxEnergyPacketCount() { return spec == PowerUnitSpec.CREATIVE ? 10 : spec.transformer() && !stepUp() ? 4 : 1; }
    @Override public long insertEu(long amount, Direction side, boolean simulate) {
        if (!canInsert(side) || amount <= 0 || isRemoved()) return 0;
        long accepted = Math.min(amount, spec.capacity - energy);
        if (!simulate && accepted > 0) { energy += accepted; setChanged(); }
        return accepted;
    }
    @Override public long extractEu(long amount, Direction side, boolean simulate) {
        if (!canExtract(side) || amount <= 0 || isRemoved()) return 0;
        long taken = Math.min(Math.min(amount, getEuStored()), EuUtil.powerFromTier(getSourceTier()));
        if (!simulate && taken > 0 && spec != PowerUnitSpec.CREATIVE) { energy -= taken; setChanged(); }
        return taken;
    }
    public static boolean isPellet(ItemStack stack) { return "rtg_pellet".equals(ContentIdentity.itemPath(stack)); }
    public static boolean accepts(PowerUnitSpec spec, int slot, ItemStack stack) {
        if (stack.isEmpty() || slot < 0 || slot >= spec.slots) return false;
        if (slot == 0) return EuItemManager.charge(stack, Long.MAX_VALUE, 1, true, true) > 0;
        if (spec == PowerUnitSpec.RT) return isPellet(stack);
        if (slot != 1) return false;
        ContainerFuel fuel = containerFuel(stack);
        if (fuel == null) return false;
        return spec == PowerUnitSpec.WATER ? fuel.fluid == Fluids.WATER && fuel.amount == 1000 : PowerFuel.forFluid(spec, fuel.fluid) != null;
    }
    @Override public Component getDisplayName() { return getBlockState().getBlock().getName(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inventory, Player player) {
        return spec.hasMenu() ? new PowerUnitMenu(PowerUnitPlatform.menuType(spec), id, inventory, spec, this, data()) : null;
    }
    private ContainerData data() {
        return new ContainerData() {
            @Override public int get(int i) { return switch(i) {
                case 0 -> (int) getEuStored(); case 1 -> mode; case 2 -> stepUp() ? 1 : 0;
                case 3 -> tankAmount; case 4 -> BuiltInRegistries.FLUID.getId(tankFluid);
                case 5 -> (int)Math.round(production * 1000); case 6 -> waterTicks;
                case 7 -> Math.max(environment > 0 ? 1 : 0,(int)Math.round(environment * 1000)); default -> 0;
            }; }
            @Override public void set(int i, int value) { }
            @Override public int getCount() { return DATA_COUNT; }
        };
    }
    @Override public int getContainerSize() { return items.size(); }
    @Override public int getMaxStackSize() { return spec.fluidFuel() ? 64 : 1; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { ItemStack s = ContainerHelper.removeItem(items, slot, amount); if (!s.isEmpty()) setChanged(); return s; }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        int max = slot == 0 || spec == PowerUnitSpec.RT || spec == PowerUnitSpec.WATER ? 1 : getMaxStackSize();
        if (stack.getCount() > max) stack.setCount(max);
        setChanged();
    }
    @Override public boolean stillValid(Player player) {
        return level != null && !isRemoved() && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX()+0.5, worldPosition.getY()+0.5, worldPosition.getZ()+0.5) <= 64;
    }
    @Override public void clearContent() { for (int i=0;i<items.size();i++) items.set(i,ItemStack.EMPTY); setChanged(); }
    @Override public boolean canPlaceItem(int slot, ItemStack stack) { return accepts(spec, slot, stack); }
    @Override public int[] getSlotsForFace(Direction side) {
        if (spec == PowerUnitSpec.WATER) return new int[]{0}; // original watermillAutomation=false
        return java.util.stream.IntStream.range(0, items.size()).toArray();
    }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        return !(spec == PowerUnitSpec.WATER && slot != 0) && accepts(spec, slot, stack)
                && (slot != 0 && spec != PowerUnitSpec.RT || items.get(slot).isEmpty());
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        return slot == 0 || (spec.fluidFuel() && slot == 2);
    }
    protected final NonNullList<ItemStack> mutableItems() { return items; }
    protected final void savePower(CompoundTag tag) {
        tag.putLong("energy",energy); tag.putDouble("fraction",fraction); tag.putInt("mode",mode);
        tag.putInt("fuelEu",fuelEu); tag.putInt("fuelRate",fuelRate); tag.putInt("waterTicks",waterTicks); tag.putInt("waterRate",waterRate);
        tag.putInt("tankAmount",tankAmount); tag.putString("tankFluid",BuiltInRegistries.FLUID.getKey(tankFluid).toString());
    }
    protected final void loadPower(CompoundTag tag) {
        energy=Math.max(0,Math.min(spec.capacity,tag.getLong("energy")));
        double value=tag.getDouble("fraction"); fraction=Double.isFinite(value) && value>=0 && value<1 ? value : 0;
        mode=Math.max(0,Math.min(2,tag.getInt("mode"))); fuelEu=Math.max(0,Math.min(256,tag.getInt("fuelEu")));
        int rate=tag.getInt("fuelRate"); fuelRate=rate==8||rate==16||rate==32?rate:32;
        waterTicks=Math.max(0,Math.min(2000,tag.getInt("waterTicks"))); waterRate=Math.max(1,Math.min(2,tag.getInt("waterRate")));
        var id=ResourceLocation.tryParse(tag.getString("tankFluid"));
        tankFluid=id==null?Fluids.EMPTY:BuiltInRegistries.FLUID.get(id);
        tankAmount=PowerFuel.forFluid(spec,tankFluid)==null?0:Math.max(0,Math.min(spec.tankCapacity,tag.getInt("tankAmount")));
        if(tankAmount==0) tankFluid=Fluids.EMPTY;
    }
}
