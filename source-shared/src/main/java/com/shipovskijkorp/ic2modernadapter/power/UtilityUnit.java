package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.energy.storage.AbstractEuStorageBlockEntity;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellHandlerLogic;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorFuelHooks;
import com.shipovskijkorp.ic2modernadapter.kinetic.HeatSource;
import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.ProcessingUpgradeRates;
import com.shipovskijkorp.ic2modernadapter.platform.PlatformServices;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilter;
import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind;
import com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeProfiles;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Ghast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Additional IC2 machine mechanics, sharing the existing native EU, HU and fluid endpoints. */
final class UtilityUnit {
    private final PowerUnitBlockEntityBase unit;
    private Fluid outputFluid=Fluids.EMPTY;
    private int outputAmount, progress, previousTicks=20, heatBuffer, heatRate, heatDrawn, fuelCredit;
    private int previousHeatDrawn, lastMaxEu, lastEu, interval=72, cooldown;
    private double sunlight;
    private boolean distillerClockInitialized;
    private BlockPos target;
    private HeatSource connectedHeat;
    private long euOffer;
    private int huOffer, huSpent;
    private long euSpent;
    private long lastTick=Long.MIN_VALUE, heatTick=Long.MIN_VALUE;
    private long nextTeleportAttempt, nextTeleportMessage;
    private final SolidFireboxCombustion solidFirebox;
    UtilityUnit(PowerUnitBlockEntityBase unit) {
        this.unit = unit;
        solidFirebox = unit.spec() == PowerUnitSpec.SOLID_HEAT ? new SolidFireboxCombustion() : null;
    }
    private PowerUnitSpec spec(){return unit.spec();}
    private Level level(){return unit.getLevel();}
    private BlockPos pos(){return unit.getBlockPos();}
    private ItemStack item(int slot){return unit.getItem(slot);}
    private Direction facing(){return unit.facing();}
    private boolean loaded(BlockPos p){return !level().isOutsideBuildHeight(p)&&level().hasChunkAt(p);}
    Fluid outputFluid(){return outputFluid;}
    int outputAmount(){return outputAmount;}
    void restoreOutput(Fluid fluid,int amount){outputFluid=fluid;outputAmount=amount;}
    int drainOutput(Fluid fluid,int amount,boolean simulate){
        if(unit.isRemoved()||fluid!=outputFluid||amount<=0)return 0;
        int n=Math.min(amount,outputAmount);
        if(n>0&&!simulate){outputAmount-=n;if(outputAmount==0)outputFluid=Fluids.EMPTY;unit.setChanged();}
        return n;
    }
    private boolean canOutput(Fluid fluid,int amount){return fluid!=Fluids.EMPTY&&amount>0&&(outputAmount==0||outputFluid==fluid)&&amount<=spec().outputTankCapacity()-outputAmount;}
    private void produce(Fluid fluid,int amount){if(!canOutput(fluid,amount))throw new IllegalStateException("Invalid utility tank output");outputFluid=fluid;outputAmount+=amount;unit.setChanged();}
    private static boolean emptyContainer(ItemStack stack){
        if(FluidCellData.isFluidCell(stack)) {
            var contents=FluidCellData.read(stack);
            return contents.fluidData().isEmpty() && contents.amountMillibuckets()<FluidCellData.CAPACITY_MILLIBUCKETS;
        }
        return CannerFluidContainers.isEmptyContainer(stack)||stack.is(Items.GLASS_BOTTLE);
    }
    private static boolean distilledWaterContainer(ItemStack stack) {
        if(stack.is(Items.BUCKET)) return true;
        if(!FluidCellData.isFluidCell(stack)) return false;
        var contents=FluidCellData.read(stack);
        return emptyContainer(stack)&&(contents.isEmpty()||contents.fluid()==KineticUnit.fluid("distilled_water"));
    }
    private static boolean waterContainer(ItemStack stack){var fuel=PowerUnitBlockEntityBase.containerFuel(stack);return UtilityVersionSupport.isWaterBottle(stack)||fuel!=null&&fuel.fluid()==Fluids.WATER;}
    private static boolean exchangerColdContainer(ItemStack stack) {
        if (stack.is(Items.BUCKET)) return true;
        if (!FluidCellData.isFluidCell(stack) || !emptyContainer(stack)) return false;
        var contents = FluidCellData.read(stack);
        return contents.isEmpty() || contents.fluid() == KineticUnit.fluid("coolant")
                || contents.fluid() == KineticUnit.fluid("pahoehoe_lava");
    }

    static boolean accepts(PowerUnitSpec spec,int slot,ItemStack stack){
        if(stack.isEmpty())return false;
        String id=ContentIdentity.itemPath(stack);
        return switch(spec){
            case PUMP -> slot==0?emptyContainer(stack):slot==2?EuStorageItemHooks.canDischarge(stack,14):slot>=3&&UpgradeProfiles.accepts(spec.id,id);
            case SOLAR_DISTILLER -> slot==0?waterContainer(stack):slot==2?distilledWaterContainer(stack):slot>=4&&slot<6&&UpgradeProfiles.accepts(spec.id,id);
            case LIQUID_EXCHANGER -> {
                if (slot == LiquidHeatExchange.HOT_CONTAINER) {
                    var fuel = PowerUnitBlockEntityBase.containerFuel(stack);
                    yield fuel != null && PowerFuel.forFluid(spec, fuel.fluid()) != null;
                }
                if (slot == LiquidHeatExchange.COLD_CONTAINER) yield exchangerColdContainer(stack);
                if (slot >= LiquidHeatExchange.UPGRADE_START && slot < LiquidHeatExchange.UPGRADE_END)
                    yield UpgradeProfiles.accepts(spec.id, id);
                yield slot >= LiquidHeatExchange.CONDUCTOR_START && slot < LiquidHeatExchange.CONDUCTOR_END
                        && "heat_conductor".equals(id);
            }
            case FLUID_HEAT -> {var fuel=PowerUnitBlockEntityBase.containerFuel(stack);yield slot==0&&fuel!=null&&PowerFuel.forFluid(spec,fuel.fluid())!=null;}
            case RT_HEAT -> PowerUnitBlockEntityBase.isPellet(stack);
            case SOLID_HEAT -> slot == 0 && GeneratorFuelHooks.isFuel(stack);
            default -> false;
        };
    }
    static boolean outputSlot(PowerUnitSpec spec, int slot) {
        return switch (spec) {
            case PUMP, FLUID_HEAT, SOLID_HEAT -> slot == 1;
            case SOLAR_DISTILLER -> slot == 1 || slot == 3;
            case LIQUID_EXCHANGER -> slot == LiquidHeatExchange.HOT_RETURN || slot == LiquidHeatExchange.COLD_RETURN;
            default -> false;
        };
    }
    private boolean canPut(int slot,ItemStack result){var current=item(slot);return result.isEmpty()||current.isEmpty()||ArmorVersionSupport.same(current,result)&&current.getCount()+result.getCount()<=current.getMaxStackSize();}
    private void add(int slot,ItemStack result){if(result.isEmpty())return;var current=item(slot);if(current.isEmpty())unit.setItem(slot,result.copy());else current.grow(result.getCount());unit.setChanged();}
    private void bottle(int in,int out){
        if(outputAmount<=0||item(in).isEmpty())return;
        ItemStack input=item(in),result=ItemStack.EMPTY;int n=0;
        if(FluidCellData.isFluidCell(input)) {
            var contents=FluidCellData.read(input);
            if(!contents.fluidData().isEmpty())return;
            var fill=FluidCellHandlerLogic.fill(input,outputFluid,outputAmount,new CompoundTag());
            if(fill.amountMillibuckets()<=0)return;
            result=fill.container(); n=fill.amountMillibuckets();
            // Like EmptyFullToOutput: partially filled single cells stay in the input slot.
            // A stack of cells is never split into an inaccessible partial item.
            if(FluidCellData.read(result).amountMillibuckets()<FluidCellData.CAPACITY_MILLIBUCKETS) {
                if(input.getCount()!=1)return;
                unit.setItem(in,result);
                drainOutput(outputFluid,n,false);
                return;
            }
        } else if(input.is(Items.BUCKET)&&outputAmount>=1000&&outputFluid.getBucket()!=Items.AIR){result=new ItemStack(outputFluid.getBucket());n=1000;}
        else if(input.is(Items.GLASS_BOTTLE)&&outputFluid==Fluids.WATER&&outputAmount>=250){result=UtilityVersionSupport.waterBottle();n=250;}
        else {
            var kind=com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind.fromNative(outputFluid);
            var fill=CannerFluidContainers.fill(input,kind,outputAmount);
            if(fill!=null){result=fill.filledContainer();n=fill.amountMb();}
        }
        if(n<=0||result.isEmpty()||!canPut(out,result))return;
        input.shrink(1);add(out,result);drainOutput(outputFluid,n,false);
    }
    ProcessingUpgradeRates pumpRates(){
        int over=0,tier=0,storage=0;
        for(int i=3;i<7;i++)switch(ContentIdentity.itemPath(item(i))){
            case "overclocker_upgrade"->over+=item(i).getCount();
            case "transformer_upgrade"->tier+=item(i).getCount();
            case "energy_storage_upgrade"->storage+=item(i).getCount();
            default->{}
        }
        return ProcessingUpgradeRates.calculate(20,1,0,1,over,tier,storage);
    }
    private record Source(BlockPos pos,Fluid fluid){}
    private Source findSource(){
        if(spec().outputTankCapacity()-outputAmount<1000)return null;
        BlockPos first=pos().relative(facing());
        if(!loaded(first))return null;
        Fluid fluid=FluidCellData.normalizeFluid(level().getFluidState(first).getType());
        if(!canOutput(fluid,1000))return null;
        var queue=new ArrayDeque<BlockPos>();var seen=new HashSet<BlockPos>();
        queue.add(first);seen.add(first);
        while(!queue.isEmpty()) {
            BlockPos p=queue.removeFirst();var state=level().getBlockState(p);
            var fs=state.getFluidState();
            if(FluidCellData.normalizeFluid(fs.getType())!=fluid)continue;
            // Never replace a waterlogged block with air. Only actual fluid source blocks.
            if(fs.isSource()&&state.getBlock() instanceof LiquidBlock)return new Source(p,fluid);
            for(Direction d:Direction.values()) {
                if(seen.size()>=UtilityRules.PUMP_SOURCE_LIMIT)break;
                BlockPos next=p.relative(d);
                if(loaded(next)&&seen.add(next)&&FluidCellData.normalizeFluid(level().getFluidState(next).getType())==fluid)queue.add(next);
            }
        }
        return null;
    }
    private void pumpTick(){
        var rates=pumpRates();
        if(unit.internalEnergy()>rates.capacity())unit.spendInternal(unit.internalEnergy()-rates.capacity());
        unit.dischargeBattery(2,Math.min(14,rates.tier()));
        if(previousTicks!=rates.ticks()){progress=ProcessingUpgradeRates.rescaleProgress(progress,previousTicks,rates.ticks());previousTicks=rates.ticks();unit.setChanged();}
        bottle(0,1);
        Source source=findSource();
        boolean active=source!=null&&unit.internalEnergy()>=rates.demand();
        if(active){
            unit.spendInternal(rates.demand());progress++;
            if(progress>=rates.ticks()){
                progress=0;
                // Recheck each source after removal; limit by available tank space.
                for(int op=0;op<Math.min(8,rates.operations())&&source!=null;op++){
                    if(!level().setBlock(source.pos(),Blocks.AIR.defaultBlockState(),3))break;
                    produce(source.fluid(),1000);source=findSource();
                }
            }
            unit.setChanged();
        }
        unit.setActive(active);transferUpgrades(3,7);
    }
    private void drainDistillerWater() {
        ItemStack input=item(0);
        if(FluidCellData.isFluidCell(input)) {
            var contents=FluidCellData.read(input);
            if(contents.fluid()!=Fluids.WATER||!contents.fluidData().isEmpty())return;
            int free=spec().tankCapacity-unit.tankAmount();
            var drain=FluidCellHandlerLogic.drain(input,Fluids.WATER,free);
            int amount=drain.amountMillibuckets();
            if(amount<=0||unit.fill(Fluids.WATER,amount,true)!=amount)return;
            ItemStack remainder=drain.container();
            boolean empty=FluidCellData.read(remainder).isEmpty();
            if(empty?!canPut(1,remainder):input.getCount()!=1)return;
            if(unit.fill(Fluids.WATER,amount,false)!=amount)return;
            if(empty){input.shrink(1);add(1,remainder);}else unit.setItem(0,remainder);
        } else if(UtilityVersionSupport.isWaterBottle(input)) {
            ItemStack empty=new ItemStack(Items.GLASS_BOTTLE);
            if(canPut(1,empty)&&unit.fill(Fluids.WATER,250,true)==250){unit.fill(Fluids.WATER,250,false);input.shrink(1);add(1,empty);}
        } else unit.fillFromContainer(0,1);
    }
    private boolean distillerWorking(){
        return UtilityRules.distillerCanWork(unit.tankAmount(),outputAmount,spec().outputTankCapacity(),sunlight)
                && canOutput(KineticUnit.fluid("distilled_water"),1);
    }
    private void distillerTick(){
        // Repair blocks and inventories from the first implementation without losing upgrades.
        if(!facing().getAxis().isHorizontal()) {
            var state=unit.getBlockState().setValue(com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock.FACING,Direction.NORTH);
            level().setBlock(pos(),state,3);
        }
        if(!distillerClockInitialized){
            var biome=level().getBiome(pos());
            interval=UtilityRules.distillerInterval(biome.value().getBaseTemperature(),biome.unwrapKey().map(key->key.location().getPath()).orElse(""));
            progress=level().random.nextInt(interval);
            distillerClockInitialized=true;
        }
        for(int i=6;i<spec().slots;i++) {
            if(item(i).isEmpty())continue;
            ItemStack extra=unit.removeItemNoUpdate(i);
            // First try to preserve the installed upgrades in the two visible slots.
            for(int j=4;j<6&&!extra.isEmpty();j++) {
                if(!accepts(spec(),j,extra))continue;
                ItemStack current=item(j);
                if(!current.isEmpty()&&!ArmorVersionSupport.same(current,extra))continue;
                int room=Math.min(PowerUnitBlockEntityBase.slotLimit(spec(),j),extra.getMaxStackSize())-current.getCount();
                if(room<=0)continue;
                int n=Math.min(room,extra.getCount());
                add(j,extra.copyWithCount(n));extra.shrink(n);
            }
            if(!extra.isEmpty())net.minecraft.world.level.block.Block.popResource(level(),pos(),extra);
            unit.setChanged();
        }
        drainDistillerWater();
        // The clock advances even if the machine is empty, full, or in darkness.
        if(++progress>=interval){
            progress=0;
            sunlight=unit.sampleSolarLight(level());
            if(distillerWorking()){
                unit.consumeFluid(1);
                produce(KineticUnit.fluid("distilled_water"),1);
            }
        }
        bottle(2,3);
        transferUpgrades(4,6);
        unit.setActive(distillerWorking());
    }
    private int pellets(){int n=0;for(int i=0;i<6;i++)if(PowerUnitBlockEntityBase.isPellet(item(i)))n++;return n;}
    private void solidFireboxTick() {
        int rate = UtilityRules.solidHeat();
        if (rate > 0 && solidFirebox.needsFuel() && !item(0).isEmpty()) {
            ItemStack fuel = item(0);
            int ticks = GeneratorFuelHooks.getFuelTicks(fuel);
            if (ticks > 0 && canPut(1, IC2Stacks.create("ashes"))) {
                ItemStack remainder = GeneratorFuelHooks.getCraftingRemainder(fuel.copyWithCount(1));
                if (remainder.isEmpty() || fuel.getCount() == 1) {
                    fuel.shrink(1);
                    if (fuel.isEmpty()) unit.setItem(0, remainder.copy());
                    solidFirebox.ignite(ticks);
                    unit.setChanged();
                }
            }
        }
        boolean burning = solidFirebox.canBurn(rate);
        if (burning) {
            if (solidFirebox.burn(rate) && level().random.nextBoolean()) {
                ItemStack ashes = IC2Stacks.create("ashes");
                if (canPut(1, ashes)) add(1, ashes);
            }
            unit.setChanged();
        }
        unit.setActive(burning);
    }
    private void heatGeneratorTick(){
        if(spec()==PowerUnitSpec.RT_HEAT){heatRate=UtilityRules.isotopeHeat(pellets());heatBuffer=Math.max(heatBuffer,heatRate);}
        else {
            unit.fillFromContainer(0,1);
            var fuel=UtilityRules.fluidHeat(BuiltInRegistries.FLUID.getKey(unit.tankFluid()).toString());
            // Retain already-paid heat across fuel changes or empty tanks.
            if(fuelCredit==0)heatRate=fuel==null?0:fuel.maxHuPerTick();
            if(heatRate>0&&heatBuffer<heatRate){
                if(fuelCredit==0&&fuel!=null&&fuel.huPerMb()>0&&unit.tankAmount()>0){unit.consumeFluid(1);fuelCredit=fuel.huPerMb();unit.setChanged();}
                int n=Math.min(heatRate-heatBuffer,fuelCredit);heatBuffer+=n;fuelCredit-=n;if(n>0)unit.setChanged();
            }
        }
        unit.setActive(heatBuffer>0);unit.setChanged();
    }
    private int exchangerBandwidth() {
        int conductors = 0;
        for (int slot = LiquidHeatExchange.CONDUCTOR_START; slot < LiquidHeatExchange.CONDUCTOR_END; slot++) {
            if ("heat_conductor".equals(ContentIdentity.itemPath(item(slot)))) conductors++;
        }
        return LiquidHeatExchange.bandwidth(conductors);
    }

    private void drainExchangerInput() {
        int in = LiquidHeatExchange.HOT_CONTAINER, out = LiquidHeatExchange.HOT_RETURN;
        ItemStack stack = item(in);
        var fuel = PowerUnitBlockEntityBase.containerFuel(stack);
        if (fuel == null || PowerFuel.forFluid(spec(), fuel.fluid()) == null) return;
        if (FluidCellData.isFluidCell(stack)) {
            int room = unit.fill(fuel.fluid(), fuel.amount(), true);
            if (room <= 0) return;
            var drain = FluidCellHandlerLogic.drain(stack, fuel.fluid(), room);
            int amount = drain.amountMillibuckets();
            if (amount <= 0) return;
            ItemStack remainder = drain.container();
            boolean empty = FluidCellData.read(remainder).isEmpty();
            if (empty ? !canPut(out, remainder) : stack.getCount() != 1) return;
            if (unit.fill(fuel.fluid(), amount, false) != amount) return;
            if (empty) {
                stack.shrink(1);
                add(out, remainder);
            } else unit.setItem(in, remainder);
        } else unit.fillFromContainer(in, out);
    }

    private void liquidExchangerTick() {
        heatRate = exchangerBandwidth();
        String id = BuiltInRegistries.FLUID.getKey(unit.tankFluid()).toString();
        var recipe = LiquidHeatExchange.recipe(id);
        if (recipe != null && heatBuffer < heatRate) {
            Fluid product = KineticUnit.fluid(recipe.output);
            int huPerMb = recipe.heatPerMb();
            int amount = LiquidHeatExchange.batch(unit.tankAmount(), outputAmount,
                    product != Fluids.EMPTY && (outputAmount == 0 || outputFluid == product), heatRate - heatBuffer, huPerMb);
            if (amount > 0) {
                unit.consumeFluid(amount);
                produce(product, amount);
                heatBuffer += amount * huPerMb;
            }
        }
        drainExchangerInput();
        bottle(LiquidHeatExchange.COLD_CONTAINER, LiquidHeatExchange.COLD_RETURN);
        unit.setActive(heatBuffer > 0);
        transferUpgrades(LiquidHeatExchange.UPGRADE_START, LiquidHeatExchange.UPGRADE_END);
    }

    private void heatClock(){long now=level().getGameTime();if(heatTick!=now){heatTick=now;previousHeatDrawn=heatDrawn;heatDrawn=0;}}
    int drawHeat(Direction side,int amount,boolean simulate){
        if ((solidFirebox == null && spec() != PowerUnitSpec.FLUID_HEAT && spec() != PowerUnitSpec.RT_HEAT
                && spec() != PowerUnitSpec.LIQUID_EXCHANGER)
                || side != facing() || amount <= 0 || level() == null || level().isClientSide() || unit.isRemoved()) return 0;
        int drawn = heatTick == level().getGameTime() ? heatDrawn : 0;
        if (solidFirebox != null) {
            int n = solidFirebox.extract(amount, UtilityRules.solidHeat(), drawn, simulate);
            if (!simulate && n > 0) { heatClock(); heatDrawn += n; unit.setChanged(); }
            return n;
        }
        int bandwidth = spec() == PowerUnitSpec.LIQUID_EXCHANGER ? exchangerBandwidth() : Math.max(heatRate, heatBuffer);
        int n=Math.min(amount,Math.min(heatBuffer,Math.max(0,bandwidth-drawn)));
        if(!simulate&&n>0){heatClock();heatBuffer-=n;heatDrawn+=n;unit.setChanged();}
        return n;
    }
    private void stirlingTick(){
        euOffer=0;euSpent=0;huSpent=0;huOffer=0;lastMaxEu=0;lastEu=0;connectedHeat=null;
        BlockPos other=pos().relative(facing());
        if(loaded(other)&&level().getBlockEntity(other) instanceof HeatSource source){
            connectedHeat=source;huOffer=source.drawHeat(facing().getOpposite(),Integer.MAX_VALUE,true);
            euOffer=UtilityRules.euFromHeat(huOffer,UtilityRules.stirlingRatio());
            lastMaxEu=(int)Math.min(Integer.MAX_VALUE,euOffer);
            if(euOffer>0){unit.emit(1);lastEu=(int)Math.min(Integer.MAX_VALUE,euSpent);}
        }
        unit.setActive(lastMaxEu>0);euOffer=0;connectedHeat=null;
    }
    long availableEu(){return euOffer;}
    long drawEu(long amount,boolean simulate){
        if(amount<=0||connectedHeat==null)return 0;
        double ratio=UtilityRules.stirlingRatio();
        long n=Math.min(amount,euOffer);
        if(simulate||n<=0)return n;
        int required=UtilityRules.heatForEu(euSpent+n,ratio)-huSpent;
        int drawn=required<=0?0:connectedHeat.drawHeat(facing().getOpposite(),required,false);
        huSpent+=drawn;
        n=Math.min(n,Math.max(0,UtilityRules.euFromHeat(huSpent,ratio)-euSpent));
        euOffer-=n;euSpent+=n;return n;
    }
    private void transferUpgrades(int first,int end){
        for(int slot=first;slot<end;slot++){
            ItemStack upgrade=item(slot);if(upgrade.isEmpty())continue;
            UpgradeKind kind=UpgradeKind.of(ContentIdentity.itemPath(upgrade));
            if(kind==null||!UpgradeProfiles.accepts(spec().id,kind)||!kind.directional())continue;
            int encoded=IC2Stacks.electricData(upgrade).getByte("dir");
            for(Direction side:Direction.values()){
                BlockPos other=pos().relative(side);
                if(!UpgradeKind.allowsSide(encoded,side.get3DDataValue())||!loaded(other))continue;
                if(kind.fluid()){
                    var remote=PlatformServices.fluids(level(),other,side.getOpposite());
                    var local=PlatformServices.fluids(level(),pos(),side);
                    if (local != null && remote != null) {
                        int budget = UpgradeKind.fluidRate(upgrade.getCount());
                        if (kind.pulling() && spec() == PowerUnitSpec.LIQUID_EXCHANGER)
                            remote.moveTo(local, f -> unit.acceptsFluid(0, f), budget, false);
                        else if (!kind.pulling() && outputAmount > 0)
                            local.moveTo(remote, f -> f == outputFluid, budget, false,
                                    (f, n) -> { if (n > 0 && canOutput(f, n)) produce(f, n); });
                    }
                    continue;
                }
                var remote=PlatformServices.items(level(),other,side.getOpposite());if(remote==null)continue;
                var filter=kind.advanced()?UpgradeFilter.predicate(upgrade,level().registryAccess()):(java.util.function.Predicate<ItemStack>)s->true;
                int remaining=UpgradeKind.itemRate(upgrade.getCount());
                if(kind.pulling())for(var resource:remote.resources()){
                    if(!filter.test(resource))continue;
                    for(int i=0;i<first&&remaining>0;i++){
                        if(!accepts(spec(),i,resource)||!canPut(i,resource.copyWithCount(1)))continue;
                        int room=Math.min(PowerUnitBlockEntityBase.slotLimit(spec(),i),resource.getMaxStackSize())-item(i).getCount();
                        if(room<=0)continue;var got=remote.extract(resource,Math.min(room,remaining),false);
                        if(!got.isEmpty()){add(i,got);remaining-=got.getCount();}
                    }
                } else for(int i=0;i<first&&remaining>0;i++){
                    var current=item(i);if(!outputSlot(spec(),i)||current.isEmpty()||!filter.test(current))continue;
                    int n=Math.min(current.getCount(),remaining);var rest=remote.insert(current.copyWithCount(n),false);int moved=n-rest.getCount();
                    if(moved>0){current.shrink(moved);remaining-=moved;unit.setChanged();}
                }
            }
        }
    }
    BlockPos target(){return target;}
    void setTarget(BlockPos next){target=next==null||next.equals(pos())?null:next.immutable();unit.setChanged();if(level()!=null)level().updateNeighbourForOutputSignal(pos(),unit.getBlockState().getBlock());}
    private void teleportTick() {
        if (!(level() instanceof ServerLevel server)) return;
        boolean coolingDown = cooldown > 0;
        if (coolingDown) { cooldown--; unit.setChanged(); }
        boolean powered = server.hasNeighborSignal(pos());
        unit.setActive(powered && target != null);
        long now = server.getGameTime();
        if (!powered || coolingDown || now < nextTeleportAttempt) return;

        BlockPos p = pos();
        var area = new AABB(p.getX()-1, p.getY(), p.getZ()-1, p.getX()+2, p.getY()+3, p.getZ()+2);
        Entity entity = server.getEntities((Entity)null, area, e -> e.isAlive() && !e.isSpectator() && !e.isPassenger())
                .stream().filter(e -> weight(e) > 0)
                .min(Comparator.comparingDouble(e -> e.distanceToSqr(p.getX()+.5, p.getY()+.5, p.getZ()+.5)))
                .orElse(null);
        if (entity == null) return;
        BlockPos arrival = target;
        if (arrival == null) { teleportFailure(entity, "unlinked"); return; }
        if (!TeleporterAccess.validPosition(server, arrival)
                || (server.hasChunkAt(arrival) && !TeleporterAccess.isTeleporter(server.getBlockState(arrival)))) {
            setTarget(null); unit.setActive(false); teleportFailure(entity, "unavailable"); return;
        }

        // Draw stored EU directly from neighboring storage, not packets.
        // Check the whole cost before loading a distant chunk or changing any stored energy.
        long cost = UtilityRules.teleportCost(weight(entity), Math.sqrt(p.distSqr(arrival)));
        if (cost <= 0) return;
        var sources = teleportSources();
        long[] balances = new long[sources.size()];
        long available = 0;
        for (int i = 0; i < balances.length; i++) {
            var source = sources.get(i);
            balances[i] = source.extractEu(Long.MAX_VALUE, source.getOutputSide(), true);
            available += balances[i];
        }
        long[] withdrawals = UtilityRules.teleportWithdrawals(cost, balances);
        if (withdrawals == null) { teleportFailure(entity, "no_power", cost, available); return; }

        var destination = TeleporterAccess.resolve(server, arrival);
        if (destination == null) {
            if (!TeleporterAccess.isTeleporter(server.getBlockState(arrival))) { setTarget(null); unit.setActive(false); }
            teleportFailure(entity, "unavailable"); return;
        }
        if (entity.isRemoved() || unit.isRemoved() || !arrival.equals(target)) return;
        double x = arrival.getX()+.5, z = arrival.getZ()+.5;
        // Preserve the original elevated arrival where possible, but a normal two-block-high
        // room above the pad must also work. Only solid blocks may obstruct the destination.
        double y = UtilityRules.teleportLandingY(arrival.getY(), height -> clearLanding(server, entity, x, height, z));
        if (!Double.isFinite(y)) { teleportFailure(entity, "blocked"); return; }

        // All operations are on the server thread. Recheck before committing the exact plan.
        for (int i = 0; i < withdrawals.length; i++) {
            var source = sources.get(i);
            if (source.isRemoved() || source.extractEu(withdrawals[i], source.getOutputSide(), true) != withdrawals[i]) {
                teleportFailure(entity, "no_power", cost, available); return;
            }
        }
        long[] paid = new long[withdrawals.length];
        for (int i = 0; i < withdrawals.length; i++) {
            var source = sources.get(i);
            if (withdrawals[i] > 0) paid[i] = source.extractEu(withdrawals[i], source.getOutputSide(), false);
            if (paid[i] != withdrawals[i]) {
                refundTeleport(sources, paid);
                teleportFailure(entity, "no_power", cost, available); return;
            }
        }
        // The server-level overload handles player connections and entity/passenger tracking.
        if (!entity.teleportTo(server, x, y, z, java.util.Set.of(), entity.getYRot(), entity.getXRot())) {
            refundTeleport(sources, paid);
            teleportFailure(entity, "failed"); return;
        }
        entity.getSelfAndPassengers().forEach(e -> { e.setDeltaMovement(Vec3.ZERO); e.fallDistance = 0; });
        destination.utilityCooldown();
        cooldown();
        for (BlockPos point : new BlockPos[]{p, arrival}) server.sendParticles(ParticleTypes.PORTAL,
                point.getX()+.5, point.getY()+1.5, point.getZ()+.5, 40, .5, .5, .5, .1);
    }

    private static boolean clearLanding(ServerLevel server, Entity entity, double x, double y, double z) {
        double dx = x-entity.getX(), dy = y-entity.getY(), dz = z-entity.getZ();
        return entity.getSelfAndPassengers().noneMatch(e -> {
            AABB box = e.getBoundingBox().move(dx, dy, dz);
            return !server.getWorldBorder().isWithinBounds(box) || server.getBlockCollisions(e, box).iterator().hasNext();
        });
    }

    private static void refundTeleport(ArrayList<AbstractEuStorageBlockEntity> sources, long[] paid) {
        for (int i = 0; i < paid.length; i++) if (paid[i] > 0) {
            var source = sources.get(i);
            if (!source.isRemoved()) source.setStoredEnergyFromItem(source.getEuStored() + paid[i]);
        }
    }

    private void teleportFailure(Entity entity, String reason, Object... args) {
        long now = level().getGameTime();
        nextTeleportAttempt = now + 10;
        if (now < nextTeleportMessage) return;
        nextTeleportMessage = now + 40;
        entity.getSelfAndPassengers().filter(e -> e instanceof ServerPlayer).forEach(e ->
                ((ServerPlayer)e).displayClientMessage(Component.translatable("message.ic2ma.teleporter."+reason, args), true));
    }

    void cooldown() { cooldown = UtilityRules.TELEPORT_COOLDOWN; unit.setChanged(); }

    private ArrayList<AbstractEuStorageBlockEntity> teleportSources() {
        var sources = new ArrayList<AbstractEuStorageBlockEntity>();
        for (Direction side : Direction.values()) {
            BlockPos neighbor = pos().relative(side);
            if (loaded(neighbor) && level().getBlockEntity(neighbor) instanceof AbstractEuStorageBlockEntity storage
                    && !storage.isRemoved() && !storage.spec().isChargepad() && storage.getEuStored() > 0) sources.add(storage);
        }
        return sources;
    }
    private static long weight(Entity e){
        if(e instanceof ItemEntity item)return stackWeight(item.getItem());
        long w=e instanceof Player?1000:e instanceof Animal||e instanceof Boat||e instanceof AbstractMinecart?100:e instanceof Ghast?2500:e instanceof WitherBoss?5000:e instanceof EnderDragon?10000:e instanceof Mob||e instanceof ArmorStand?500:0;
        if(w>0&&GeneralConfig.bool("balance/teleporterUseInventoryWeight",false)){
            if(e instanceof Player p){for(int i=0;i<36;i++)w+=stackWeight(p.getInventory().getItem(i));w+=stackWeight(p.getOffhandItem());}
            else if(e instanceof LivingEntity living)for(ItemStack s:living.getHandSlots())w+=stackWeight(s);
            if(e instanceof LivingEntity living)for(ItemStack s:living.getArmorSlots())w+=stackWeight(s);
        }
        for(Entity passenger:e.getPassengers())w+=weight(passenger);
        return w;
    }
    private static int stackWeight(ItemStack stack){return stack.isEmpty()?0:UtilityRules.stackWeight(stack.getCount(),stack.getMaxStackSize());}
    void tick(){
        long now=level().getGameTime();if(lastTick==now)return;lastTick=now;heatClock();
        switch(spec()){
            case PUMP->pumpTick();case SOLAR_DISTILLER->distillerTick();case FLUID_HEAT,RT_HEAT->heatGeneratorTick();case SOLID_HEAT->solidFireboxTick();case LIQUID_EXCHANGER->liquidExchangerTick();case STIRLING_EU->stirlingTick();case TELEPORTER->teleportTick();default->{}
        }
    }
    int data(int index) {
        if (solidFirebox != null) return switch (index) {
            case 8 -> solidFirebox.remainingTicks();
            case 9 -> solidFirebox.totalTicks();
            case 12 -> solidFirebox.storedHeat();
            case 13 -> UtilityRules.solidHeat();
            case 14 -> previousHeatDrawn;
            default -> 0;
        };
        return switch(index){case 8->progress;case 9->spec()==PowerUnitSpec.PUMP?pumpRates().ticks():interval;case 10->outputAmount;case 11->BuiltInRegistries.FLUID.getId(outputFluid);case 12->heatBuffer;case 13->heatRate;case 14->previousHeatDrawn;case 15->lastMaxEu;case 16->lastEu;case 17->(int)Math.round(sunlight*1000);case 18->(int)unit.getEuCapacity();case 19->spec()==PowerUnitSpec.SOLAR_DISTILLER&&distillerWorking()?1:0;default->0;};}
    void save(CompoundTag tag){
        if (solidFirebox != null) {
            tag.putInt("solidFireboxTicks", solidFirebox.remainingTicks());
            tag.putInt("solidFireboxTotal", solidFirebox.totalTicks());
            tag.putInt("solidFireboxHeat", solidFirebox.storedHeat());
            return;
        }
        tag.putString("utilityOutputFluid",BuiltInRegistries.FLUID.getKey(outputFluid).toString());tag.putInt("utilityOutputAmount",outputAmount);
        tag.putInt("utilityProgress",progress);tag.putInt("utilityTicks",previousTicks);tag.putInt("utilityHeat",heatBuffer);tag.putInt("utilityRate",heatRate);tag.putInt("utilityFuelCredit",fuelCredit);tag.putInt("teleportCooldown",cooldown);
        if(target!=null)tag.putLong("teleportTarget",target.asLong());else tag.remove("teleportTarget");
    }
    void load(CompoundTag tag){
        if (solidFirebox != null) {
            solidFirebox.restore(tag.getInt("solidFireboxTicks"), tag.getInt("solidFireboxTotal"),
                    tag.getInt("solidFireboxHeat"));
            return;
        }
        ResourceLocation id=ResourceLocation.tryParse(tag.getString("utilityOutputFluid"));
        outputFluid=id==null?Fluids.EMPTY:BuiltInRegistries.FLUID.getOptional(id).orElse(Fluids.EMPTY);
        outputAmount=outputFluid==Fluids.EMPTY?0:Math.max(0,Math.min(spec().outputTankCapacity(),tag.getInt("utilityOutputAmount")));if(outputAmount==0)outputFluid=Fluids.EMPTY;
        progress=Math.max(0,Math.min(144,tag.getInt("utilityProgress")));previousTicks=Math.max(1,Math.min(144,tag.getInt("utilityTicks")));
        distillerClockInitialized=false;sunlight=0;
        heatBuffer=Math.max(0,Math.min(spec() == PowerUnitSpec.LIQUID_EXCHANGER ? LiquidHeatExchange.bandwidth(10) : 6400,tag.getInt("utilityHeat")));heatRate=Math.max(0,Math.min(6400,tag.getInt("utilityRate")));fuelCredit=Math.max(0,Math.min(6400,tag.getInt("utilityFuelCredit")));
        target=tag.contains("teleportTarget")?BlockPos.of(tag.getLong("teleportTarget")):null;if(pos().equals(target))target=null;
        cooldown=Math.max(0,Math.min(UtilityRules.TELEPORT_COOLDOWN,tag.getInt("teleportCooldown")));
    }
}
