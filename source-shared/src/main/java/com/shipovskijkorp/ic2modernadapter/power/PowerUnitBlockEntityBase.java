package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.energy.util.EuUtil;
import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.kinetic.RotorSpec;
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
public abstract class PowerUnitBlockEntityBase extends BlockEntity implements IEuEnergyStorage, WorldlyContainer, MenuProvider,
        com.shipovskijkorp.ic2modernadapter.kinetic.KineticSource, com.shipovskijkorp.ic2modernadapter.kinetic.HeatSource {
    public static final int REDSTONE = 0, STEP_DOWN = 1, STEP_UP = 2;
    private final PowerUnitSpec spec;
    private final NonNullList<ItemStack> items;
    private long energy;
    private double fraction;
    private int mode = REDSTONE;
    private final LiquidFuelLedger liquidFuel = new LiquidFuelLedger();
    private final WaterMillFuelState waterFuel = new WaterMillFuelState();
    private int waterBlocks = -1, waterTicker = -1;
    private float millRotorSpeed;
    private final MillActivityWindow millActivity = new MillActivityWindow();
    private Fluid tankFluid = Fluids.EMPTY;
    private int tankAmount;
    private double environment;
    private long environmentPeriod = Long.MIN_VALUE;
    private double production;
    private long obstructionPeriod = Long.MIN_VALUE;
    private int obstacles;
    private final KineticUnit kinetic;
    private final UtilityUnit utility;
    public static final int DATA_COUNT = 20;

    protected PowerUnitBlockEntityBase(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        spec = java.util.Objects.requireNonNull(PowerUnitSpec.from(state));
        items = NonNullList.withSize(spec.slots, ItemStack.EMPTY);
        kinetic = spec.kineticBranch() ? new KineticUnit(this) : null;
        utility = spec.utility() ? new UtilityUnit(this) : null;
    }
    public final PowerUnitSpec spec() { return spec; }
    public final Fluid tankFluid() { return tankFluid; }
    public final int tankAmount() { return tankAmount; }
    public record TankSnapshot(Fluid fluid, int amount, Fluid outputFluid, int outputAmount) {}
    public final TankSnapshot tankSnapshot() { return new TankSnapshot(tankFluid, tankAmount, outputFluid(), outputAmount()); }
    public final void restoreTank(TankSnapshot snapshot) { tankFluid = snapshot.fluid(); tankAmount = snapshot.amount(); if(kinetic!=null) kinetic.restoreOutput(snapshot.outputFluid(),snapshot.outputAmount()); if(utility!=null) utility.restoreOutput(snapshot.outputFluid(),snapshot.outputAmount()); }
    public final int fill(Fluid fluid, int amount, boolean simulate) {
        if(spec==PowerUnitSpec.STEAM_KU && KineticUnit.acceptsTurbineWater(fluid)) return kinetic.fillTurbineWater(fluid,amount,simulate);
        if (isRemoved() || amount <= 0 || PowerFuel.forFluid(spec, fluid) == null || (tankAmount > 0 && tankFluid != fluid)) return 0;
        int accepted = Math.min(amount, spec.tankCapacity - tankAmount);
        if (!simulate && accepted > 0) { tankFluid = fluid; tankAmount += accepted; setChanged(); }
        return accepted;
    }
    void consumeFluid(int amount) {
        tankAmount -= amount;
        if (tankAmount == 0) tankFluid = Fluids.EMPTY;
    }
    record ContainerFuel(Fluid fluid, int amount, ItemStack remainder) {}
    static ContainerFuel containerFuel(ItemStack stack) {
        if (com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.isFluidCell(stack)) {
            var contents = com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.read(stack);
            if (contents.isEmpty() || !contents.fluidData().isEmpty()) return null;
            return new ContainerFuel(contents.fluid(), contents.amountMillibuckets(),
                    com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.withContents(stack, Fluids.EMPTY, 0));
        }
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
    private void fillFromContainer() { fillFromContainer(1,2); }
    void fillFromContainer(int inputSlot, int outputSlot) {
        ContainerFuel fuel = containerFuel(items.get(inputSlot));
        if (fuel == null || fill(fuel.fluid, fuel.amount, true) != fuel.amount) return;
        ItemStack output = items.get(outputSlot), remainder = fuel.remainder;
        if (!remainder.isEmpty() && !output.isEmpty() && (!ArmorVersionSupport.same(output, remainder)
                || output.getCount() + remainder.getCount() > output.getMaxStackSize())) return;
        if (fill(fuel.fluid, fuel.amount, false) != fuel.amount) return;
        items.get(inputSlot).shrink(1);
        if (output.isEmpty()) items.set(outputSlot, remainder.copy()); else if (!remainder.isEmpty()) output.grow(remainder.getCount());
        setChanged();
    }
    public final void serverTick() {
        Level level = getLevel();
        if (level == null || level.isClientSide() || isRemoved()) return;
        if (utility != null) { utility.tick(); return; }
        if (kinetic != null) { kinetic.tick(); return; }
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
        if (spec == PowerUnitSpec.WATER) {
            double generated = com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.generator("water") == 0 ? 0 : water(level) * com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.generator("water");
            production = generated;
            if (generated > 0) {
                double stored = Math.min(spec.capacity, energy + fraction + generated);
                long nextEnergy = (long) stored;
                double nextFraction = stored - nextEnergy;
                if (nextEnergy != energy || Double.compare(nextFraction, fraction) != 0) {
                    energy = nextEnergy;
                    fraction = nextFraction;
                    setChanged();
                }
            }
            // TileEntityWaterGenerator overrides isConverting() to return fuel > 0,
            // so stored fuel is consumed even when the EU buffer cannot accept the output.
            updateActiveState(generated > 0);
            emit(1);
            return;
        }
        double multiplier = com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.generator(switch (spec) {
            case GEO -> "geothermal"; case RT -> "radioisotope"; case SOLAR -> "solar"; case WIND -> "wind"; default -> "semifluid";
        });
        double generated = energy >= spec.capacity || multiplier == 0 ? 0 : multiplier * switch (spec) {
            case GEO -> geothermal();
            case SEMIFLUID -> semifluid();
            case RT -> radioisotope();
            case SOLAR -> environment;
            case WIND -> energy + fraction + environment * multiplier <= spec.capacity ? environment : 0;
            default -> 0;
        };
        production = generated;
        if (generated > 0) {
            double stored = Math.min(spec.capacity, energy + fraction + generated);
            energy = (long) stored;
            fraction = stored - energy;
            setChanged();
        }
        updateActiveState(generated > 0);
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
        if (property != null) {
            int amount = liquidFuel.planRefill(tankAmount, property.energyPerMb(), property.rate(), spec.capacity - energy);
            if (amount > 0) {
                consumeFluid(amount);
                liquidFuel.recordFuel(amount, property.energyPerMb(), property.rate());
                setChanged();
            }
        }
        int made = liquidFuel.produce(spec.capacity - energy);
        if (made > 0) setChanged();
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
    double solar(Level level) {
        if (refreshEnvironment(level)) {
            environment = sampleSolarLight(level);
        }
        return environment;
    }
    // Distillers sample on their own production clock, not the generator's 128-tick cache.
    double sampleSolarLight(Level level) {
        BlockPos above = worldPosition.above();
        double sun = Math.max(0, Math.min(1, Math.cos(level.getTimeOfDay(1.0F) * Math.PI * 2) * 2 + 0.2));
        if (!level.dimensionType().hasSkyLight()) return 0;
        var biome = level.getBiome(above);
        if (!biome.is(Biomes.DESERT) && !biome.is(Biomes.BEACH)) {
            sun *= 1 - level.getRainLevel(1.0F) * 5 / 16;
            sun *= 1 - level.getThunderLevel(1.0F) * 5 / 16;
        }
        return sun * level.getBrightness(LightLayer.SKY, above) / 15;
    }
    private double water(Level level) {
        if (waterBlocks < 0) {
            updateWaterCount(level);
            waterTicker = level.random.nextInt(128);
        }

        if (waterFuel.canAcceptContainer()) {
            ItemStack stack = items.get(1);
            if (!stack.isEmpty()) {
                ContainerFuel fuel = containerFuel(stack);
                if (fuel != null && fuel.fluid == Fluids.WATER && fuel.amount > 0) {
                    boolean returnsContainer = WaterMillLogic.returnsContainer(
                            ContentIdentity.itemPath(stack), !fuel.remainder.isEmpty());
                    if (waterFuel.acceptContainer(stack.getCount(), returnsContainer)) {
                        if (returnsContainer) {
                            items.set(1, fuel.remainder.copy());
                        } else {
                            stack.shrink(1);
                            if (stack.isEmpty()) items.set(1, ItemStack.EMPTY);
                        }
                        setChanged();
                    }
                }
            } else if (!waterFuel.hasFuel()) {
                // Passive generation only runs when the liquid slot is empty. Returned
                // containers intentionally block it until the player removes them.
                if (++waterTicker % 128 == 0) updateWaterCount(level);
                waterFuel.accumulatePassive(waterBlocks);
            }
        }

        double generated = 0;
        if (waterFuel.hasFuel()) {
            generated = waterFuel.convertTick();
            setChanged();
        }
        updateMillRotorSpeed(WaterMillLogic.rotorSpeed(waterFuel.remainingTicks(), waterBlocks));
        return generated;
    }
    private void updateWaterCount(Level level) {
        int count = 0;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-1, -1, -1), worldPosition.offset(1, 1, 1))) {
            if (!p.equals(worldPosition) && level.getFluidState(p).is(FluidTags.WATER)) count++;
        }
        waterBlocks = count;
        environment = count / 100.0;
    }
    private void updateMillRotorSpeed(float speed) {
        float safeSpeed = Float.isFinite(speed) ? Math.max(0, Math.min(2, speed)) : 0;
        if (Math.abs(millRotorSpeed - safeSpeed) < 0.0001F) return;
        millRotorSpeed = safeSpeed;
        if (level != null && !level.isClientSide() && !isRemoved()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, 2);
        }
    }
    private void updateActiveState(boolean active) {
        if (spec != PowerUnitSpec.WIND && spec != PowerUnitSpec.WATER) {
            setActive(active);
            return;
        }
        millActivity.tick(active, () -> level.random.nextInt(256), this::setActive);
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
        updateMillRotorSpeed(environment > 0 ? 1.0F : 0.0F);
        return environment;
    }
    private boolean stepUp() {
        if (!spec.transformer()) return false;
        return mode == STEP_UP || (mode == REDSTONE && level != null && level.hasNeighborSignal(worldPosition));
    }
    Direction facing() { return getBlockState().getValue(MachineFacingBlock.FACING); }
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
    void setActive(boolean active) {
        BlockState state = getBlockState();
        if (state.getValue(MachineFacingBlock.ACTIVE) != active) level.setBlock(worldPosition, state.setValue(MachineFacingBlock.ACTIVE, active), 3);
    }
    void emit(int packets) {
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
    long internalEnergy() { return energy; }
    void spendInternal(long amount) { if(amount>0) {energy=Math.max(0,energy-amount);setChanged();} }
    void dischargeBattery(int slot,int tier) {
        long n=spec==PowerUnitSpec.PUMP ? com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks.dischargeIntoStorage(items.get(slot),getEuCapacity()-energy,tier,false) : EuItemManager.discharge(items.get(slot),getEuCapacity()-energy,tier,false,true,false);
        if(n>0) {energy+=n;setChanged();}
    }
    public final boolean acceptsFluid(int tank,Fluid fluid) {
        return tank==0?PowerFuel.forFluid(spec,fluid)!=null:tank==1 && spec==PowerUnitSpec.STEAM_KU && KineticUnit.acceptsTurbineWater(fluid);
    }
    public final Fluid outputFluid() { return utility!=null?utility.outputFluid():kinetic==null?Fluids.EMPTY:kinetic.outputFluid(); }
    public final int outputAmount() { return utility!=null?utility.outputAmount():kinetic==null?0:kinetic.outputAmount(); }
    public final int drainOutput(Fluid fluid,int amount,boolean simulate) { return utility!=null?utility.drainOutput(fluid,amount,simulate):kinetic==null?0:kinetic.drainOutput(fluid,amount,simulate); }
    public final void crank(net.minecraft.server.level.ServerPlayer player) {if(kinetic!=null)kinetic.crank(player);}
    int manualClickAmount(net.minecraft.server.level.ServerPlayer player) {return player.connection==null?20:400;}
    public final void adjustBoiler(int button) {if(kinetic!=null)kinetic.adjust(button);}
    public final int rotorStatus() {return kinetic==null?0:kinetic.rotorStatus();}
    public final int windObstructions() {return kinetic==null?obstacles:kinetic.obstructions();}
    public final double effectiveWind() {return kinetic==null?WindField.sample(level,worldPosition.getY())*Math.max(0,1-obstacles/567.0):kinetic.wind();}
    public final int rotorMaterial() {return kinetic!=null?kinetic.material():spec.rotorVisual()?RotorSpec.IRON.ordinal():-1;}
    public final int rotorDiameter() {return kinetic!=null?kinetic.diameter():spec.rotorVisual()?2:0;}
    public final float rotorSpeed() {return kinetic!=null?kinetic.speed():spec.rotorVisual()?millRotorSpeed:0;}
    protected final CompoundTag rotorVisualTag() {
        if (kinetic != null && spec.rotor()) return kinetic.visualTag();
        if (spec == PowerUnitSpec.WIND || spec == PowerUnitSpec.WATER) {
            CompoundTag tag = new CompoundTag();
            tag.putBoolean("rotorVisual", true);
            tag.putInt("material", RotorSpec.IRON.ordinal());
            tag.putInt("diameter", 2);
            tag.putFloat("speed", millRotorSpeed);
            return tag;
        }
        return new CompoundTag();
    }
    protected final boolean loadRotorVisual(CompoundTag tag) {
        if (!tag.getBoolean("rotorVisual")) return false;
        if (kinetic != null && spec.rotor()) kinetic.loadVisual(tag);
        else if (spec == PowerUnitSpec.WIND || spec == PowerUnitSpec.WATER) {
            float speed = tag.getFloat("speed");
            millRotorSpeed = Float.isFinite(speed) ? Math.max(0, Math.min(2, speed)) : 0;
        } else return false;
        return true;
    }
    @Override public int kineticBandwidth(Direction side) {return kinetic==null?0:kinetic.bandwidth(side);}
    @Override public int drawKinetic(Direction side,int amount,boolean simulate) {return kinetic==null?0:kinetic.draw(side,amount,simulate);}
    @Override public int drawHeat(Direction side,int amount,boolean simulate) {return utility!=null?utility.drawHeat(side,amount,simulate):kinetic==null?0:kinetic.drawHeat(side,amount,simulate);}
    @Override public long getEuStored() { return spec == PowerUnitSpec.STIRLING_EU ? utility.availableEu() : spec == PowerUnitSpec.KINETIC_EU ? kinetic.availableEu() : spec == PowerUnitSpec.CREATIVE ? spec.capacity : energy; }
    @Override public long getEuCapacity() { return spec==PowerUnitSpec.PUMP?utility.pumpRates().capacity():spec==PowerUnitSpec.STIRLING_EU?utility.availableEu():spec.capacity; }
    @Override public int getSinkTier() { return spec==PowerUnitSpec.PUMP?Math.min(14,utility.pumpRates().tier()):spec.electricSink() ? (spec==PowerUnitSpec.CONDENSER?Math.min(14,3+("transformer_upgrade".equals(ContentIdentity.itemPath(items.get(3)))?items.get(3).getCount():0)):4) : spec.transformer() ? spec.lowTier + (stepUp() ? 0 : 1) : 0; }
    @Override public int getSourceTier() { return spec==PowerUnitSpec.STIRLING_EU||spec==PowerUnitSpec.KINETIC_EU?Math.max(2,EuUtil.tierFromPower(getEuStored())) : spec.transformer() ? spec.lowTier + (stepUp() ? 1 : 0) : 1; }
    @Override public boolean canInsert(Direction side) { return side!=null && (spec.electricSink() ? spec!=PowerUnitSpec.ELECTRIC_KU || side!=facing() : spec.transformer() && (stepUp() != (side == facing()))); }
    @Override public boolean canExtract(Direction side) { return side!=null && (spec.utility()?spec==PowerUnitSpec.STIRLING_EU && side!=facing():spec.kineticBranch()?spec==PowerUnitSpec.KINETIC_EU && side!=facing():!spec.transformer() || (stepUp() == (side == facing()))); }
    @Override public boolean isFullEnergyOutput() { return spec.transformer(); }
    @Override public boolean sendMultipleEnergyPackets() { return spec.transformer() || spec == PowerUnitSpec.CREATIVE; }
    @Override public int getMaxEnergyPacketCount() { return spec == PowerUnitSpec.CREATIVE ? 10 : spec.transformer() && !stepUp() ? 4 : 1; }
    @Override public long insertEu(long amount, Direction side, boolean simulate) {
        if (!canInsert(side) || amount <= 0 || isRemoved()) return 0;
        long accepted = Math.min(amount, Math.max(0,getEuCapacity() - energy));
        if (!simulate && accepted > 0) { energy += accepted; setChanged(); }
        return accepted;
    }
    @Override public long extractEu(long amount, Direction side, boolean simulate) {
        if (!canExtract(side) || amount <= 0 || isRemoved()) return 0;
        if(spec==PowerUnitSpec.STIRLING_EU) return utility.drawEu(Math.min(amount,EuUtil.powerFromTier(getSourceTier())),simulate);
        if(spec==PowerUnitSpec.KINETIC_EU) return kinetic.drawEu(Math.min(amount,EuUtil.powerFromTier(getSourceTier())),simulate);
        long taken = Math.min(Math.min(amount, getEuStored()), EuUtil.powerFromTier(getSourceTier()));
        if (!simulate && taken > 0 && spec != PowerUnitSpec.CREATIVE) { energy -= taken; setChanged(); }
        return taken;
    }
    public static boolean isPellet(ItemStack stack) { return "rtg_pellet".equals(ContentIdentity.itemPath(stack)); }
    public static boolean accepts(PowerUnitSpec spec, int slot, ItemStack stack) {
        if (stack.isEmpty() || slot < 0 || slot >= spec.slots) return false;
        if (spec.utility()) return UtilityUnit.accepts(spec,slot,stack);
        if (spec.kineticBranch()) {
            String id=ContentIdentity.itemPath(stack);
            return switch(spec) {
                case WIND_KU, WATER_KU -> {var rotor=com.shipovskijkorp.ic2modernadapter.kinetic.RotorSpec.of(stack);yield slot==0 && rotor!=null && (spec==PowerUnitSpec.WIND_KU || rotor.acceptsWater());}
                case ELECTRIC_KU, ELECTRIC_HEAT -> slot==0? EuItemManager.discharge(stack,Long.MAX_VALUE,4,true,true,true)>0 : id.equals(spec==PowerUnitSpec.ELECTRIC_KU?"electric_motor":"coil");
                case STEAM_KU -> slot==0?"steam_turbine".equals(id):com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeProfiles.accepts(spec.id,id);
                case STIRLING_KU -> slot==0?containerFuel(stack)!=null && KineticUnit.huPerMb(containerFuel(stack).fluid())>0:slot==2?CannerFluidContainers.isEmptyContainer(stack):slot>=4 && com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeProfiles.accepts(spec.id,id);
                case CONDENSER -> slot==0?EuItemManager.discharge(stack,Long.MAX_VALUE,14,true,true,true)>0:slot==1?CannerFluidContainers.isEmptyContainer(stack):slot==3?com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeProfiles.accepts(spec.id,id):slot>=4 && "heat_vent".equals(id);
                default -> false;
            };
        }
        if (slot == 0) return EuItemManager.charge(stack, Long.MAX_VALUE, 1, true, true) > 0;
        if (spec == PowerUnitSpec.RT) return isPellet(stack);
        if (slot != 1) return false;
        ContainerFuel fuel = containerFuel(stack);
        if (fuel == null) return false;
        return spec == PowerUnitSpec.WATER ? fuel.fluid == Fluids.WATER && fuel.amount > 0 : PowerFuel.forFluid(spec, fuel.fluid) != null;
    }
    public static int slotLimit(PowerUnitSpec spec,int slot) {
        if (spec == PowerUnitSpec.LIQUID_EXCHANGER && slot >= LiquidHeatExchange.CONDUCTOR_START) return 1;
        if(spec.utility()) return spec==PowerUnitSpec.RT_HEAT?1:64;
        if(spec.kineticBranch()) return switch(spec) {
            case STIRLING_KU -> 64;
            case STEAM_KU -> slot==0?1:64;
            case CONDENSER -> slot==0||slot>=4?1:64;
            default -> 1;
        };
        if (slot == 0 || spec == PowerUnitSpec.RT) return 1;
        if (spec == PowerUnitSpec.WATER) return 64;
        return spec.fluidFuel() ? 64 : 1;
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
                case 5 -> (int)Math.round(production * 1000); case 6 -> waterFuel.remainingTicks();
                case 7 -> Math.max(environment > 0 ? 1 : 0,(int)Math.round(environment * 1000)); default -> utility!=null?utility.data(i):kinetic==null?0:kinetic.data(i);
            }; }
            @Override public void set(int i, int value) { }
            @Override public int getCount() { return DATA_COUNT; }
        };
    }
    @Override public int getContainerSize() { return items.size(); }
    @Override public int getMaxStackSize() { return (spec.utility() && spec!=PowerUnitSpec.RT_HEAT) || spec.fluidFuel() || spec == PowerUnitSpec.WATER ? 64 : 1; }
    @Override public boolean isEmpty() { return items.stream().allMatch(ItemStack::isEmpty); }
    @Override public ItemStack getItem(int slot) { return items.get(slot); }
    @Override public ItemStack removeItem(int slot, int amount) { ItemStack s = ContainerHelper.removeItem(items, slot, amount); if (!s.isEmpty()) setChanged(); return s; }
    @Override public ItemStack removeItemNoUpdate(int slot) { return ContainerHelper.takeItem(items, slot); }
    @Override public void setItem(int slot, ItemStack stack) {
        items.set(slot, stack);
        int max = Math.min(slotLimit(spec,slot),stack.getMaxStackSize());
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
        if (spec == PowerUnitSpec.LIQUID_EXCHANGER) {
            // Directions are preferences only when two I/O slot classes accept the same
            // resource. These inputs are disjoint, and the upgrade slots are manual-only.
            return java.util.stream.IntStream.range(0, items.size())
                    .filter(i -> i < LiquidHeatExchange.UPGRADE_START || i >= LiquidHeatExchange.UPGRADE_END)
                    .toArray();
        }
        if (spec == PowerUnitSpec.WATER) return new int[]{0}; // original watermillAutomation=false
        // The extra historical distiller slots are only retained for save migration.
        if (spec == PowerUnitSpec.SOLAR_DISTILLER) return new int[]{0,1,2,3,4,5};
        return java.util.stream.IntStream.range(0, items.size()).toArray();
    }
    @Override public boolean canPlaceItemThroughFace(int slot, ItemStack stack, Direction side) {
        if (spec == PowerUnitSpec.LIQUID_EXCHANGER && slot >= LiquidHeatExchange.UPGRADE_START
                && slot < LiquidHeatExchange.UPGRADE_END) return false;
        if(spec.utility()) return accepts(spec,slot,stack) && items.get(slot).getCount()<slotLimit(spec,slot);
        if(spec.kineticBranch()) {
            if(!accepts(spec,slot,stack) || items.get(slot).getCount()>=slotLimit(spec,slot)) return false;
            return switch(spec) {
                case ELECTRIC_KU, ELECTRIC_HEAT -> slot>=1;
                case STEAM_KU, WIND_KU, WATER_KU -> slot==0;
                case STIRLING_KU -> slot==0 || slot==2;
                case CONDENSER -> slot==1 || slot>=4;
                default -> false;
            };
        }
        return !(spec == PowerUnitSpec.WATER && slot != 0) && accepts(spec, slot, stack)
                && (slot != 0 && spec != PowerUnitSpec.RT || items.get(slot).isEmpty());
    }
    @Override public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction side) {
        if(spec.utility()) return UtilityUnit.outputSlot(spec,slot) || spec==PowerUnitSpec.RT_HEAT;
        if(spec.kineticBranch()) return spec.rotor() && slot==0 || spec==PowerUnitSpec.STIRLING_KU && (slot==1||slot==3) || spec==PowerUnitSpec.CONDENSER && slot==2;
        return slot == 0 || (spec.fluidFuel() && slot == 2);
    }
    public final BlockPos teleportTarget() {return spec==PowerUnitSpec.TELEPORTER?utility.target():null;}
    final void utilityCooldown() {if(spec==PowerUnitSpec.TELEPORTER)utility.cooldown();}
    public final void setTeleportTarget(BlockPos target) {if(spec==PowerUnitSpec.TELEPORTER)utility.setTarget(target);}
    protected final NonNullList<ItemStack> mutableItems() { return items; }
    protected final void savePower(CompoundTag tag) {
        tag.putLong("energy",energy); tag.putDouble("fraction",fraction); tag.putInt("mode",mode);
        tag.putInt("fuelEu",liquidFuel.pending()); tag.putInt("fuelRate",liquidFuel.rate()); tag.putInt("waterTicks",waterFuel.remainingTicks()); tag.putInt("waterRate",waterFuel.outputRate());
        tag.putInt("tankAmount",tankAmount); tag.putString("tankFluid",BuiltInRegistries.FLUID.getKey(tankFluid).toString());
        if(kinetic!=null) kinetic.save(tag);
        if(utility!=null) utility.save(tag);
    }
    protected final void loadPower(CompoundTag tag) {
        energy=Math.max(0,Math.min(spec==PowerUnitSpec.PUMP?Integer.MAX_VALUE:spec.capacity,tag.getLong("energy")));
        double value=tag.getDouble("fraction"); fraction=Double.isFinite(value) && value>=0 && value<1 ? value : 0;
        mode=Math.max(0,Math.min(2,tag.getInt("mode")));
        liquidFuel.restore(tag.getInt("fuelEu"),tag.getInt("fuelRate"));
        waterFuel.restoreFuel(tag.getInt("waterTicks"), tag.getInt("waterRate"));
        var id=ResourceLocation.tryParse(tag.getString("tankFluid"));
        tankFluid=id==null?Fluids.EMPTY:BuiltInRegistries.FLUID.get(id);
        tankAmount=PowerFuel.forFluid(spec,tankFluid)==null?0:Math.max(0,Math.min(spec.tankCapacity,tag.getInt("tankAmount")));
        if(tankAmount==0) tankFluid=Fluids.EMPTY;
        if(kinetic!=null) kinetic.load(tag);
        if(utility!=null) utility.load(tag);
    }
}
