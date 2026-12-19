package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.kinetic.HeatSource;
import com.shipovskijkorp.ic2modernadapter.kinetic.RotorSpec;
import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** KU and the small group of HU/steam machines necessary to use it. No loader APIs here. */
final class KineticUnit {
    private final PowerUnitBlockEntityBase unit;
    private int buffer, offer, rotorStatus, obstructions, condensation, heatBuffer, liquidHeat, progress;
    private int conversionCredit, coastDistance;
    private Direction sampledFacing;
    private RotorSpec sampledRotor;
    private boolean sampledOcean, sampledRiver, steamBlocked, steamThrottled;
    private int outputAmount, pressure, feed, calcification, inputHeat, outputSteam, lastEu, maxEu;
    private Fluid outputFluid=Fluids.EMPTY, boilerOutput=Fluids.EMPTY;
    private double wind, temperature=25;
    private float rotation;
    private long tick=Long.MIN_VALUE, manualTick=Long.MIN_VALUE, drawTick=Long.MIN_VALUE;
    private int clicks, heatDrawn, naturalDrawn;
    private int visualDiameter, visualMaterial=-1;
    private float visualSpeed;
    private boolean venting, rightFacing=true;
    KineticUnit(PowerUnitBlockEntityBase unit) { this.unit=unit; }
    private Level level() { return unit.getLevel(); }
    private BlockPos pos() { return unit.getBlockPos(); }
    private Direction facing() { return unit.facing(); }
    private PowerUnitSpec spec() { return unit.spec(); }
    private ItemStack item(int slot) { return unit.getItem(slot); }
    private static String path(ItemStack stack) { return ContentIdentity.itemPath(stack); }
    static Fluid fluid(String id) { return BuiltInRegistries.FLUID.get(ResourceLocation.tryParse("ic2ma:"+id)); }
    static boolean steam(Fluid f) { return f!=Fluids.EMPTY && (f==fluid("steam") || f==fluid("superheated_steam")); }
    static Fluid hotFor(Fluid f) { return f==Fluids.WATER?fluid("hot_water"):f==fluid("coolant")?fluid("hot_coolant"):Fluids.EMPTY; }
    static int huPerMb(Fluid f) { return f==Fluids.WATER?1:f==fluid("coolant")?20:0; }
    private int count(String id,int from,int to) {
        int n=0; for(int i=from;i<to;i++) if(id.equals(path(item(i)))) n++; return n;
    }
    private boolean outputSide(Direction side) {
        if(side==null) return false;
        return switch(spec()) {
            case MANUAL_KU -> true;
            case WIND_KU, WATER_KU -> side==facing().getOpposite();
            case ELECTRIC_KU, STEAM_KU, STIRLING_KU -> side==facing();
            default -> false;
        };
    }
    void crank(ServerPlayer player) {
        if(spec()!=PowerUnitSpec.MANUAL_KU || player.getFoodData().getFoodLevel()<=6) return;
        long now=level().getGameTime();
        if(now!=manualTick) { manualTick=now; clicks=0; }
        if(clicks>=10) return;
        clicks++; buffer=Math.min(1000,buffer+unit.manualClickAmount(player));
        player.causeFoodExhaustion(.25f); unit.setChanged();
    }
    int bandwidth(Direction side) {
        if(!outputSide(side)) return 0;
        return switch(spec()) {
            case MANUAL_KU -> 1000;
            case ELECTRIC_KU -> count("electric_motor",1,11)*100;
            case STIRLING_KU -> 2000;
            case WIND_KU, WATER_KU, STEAM_KU -> offer;
            default -> 0;
        };
    }
    int draw(Direction side,int amount,boolean simulate) {
        if(amount<=0 || level()==null || level().isClientSide() || unit.isRemoved()) return 0;
        int limit=bandwidth(side); if(limit<=0) return 0;
        if(spec().rotor()) {
            // Weather/geometry are sampled periodically; the offer itself renews once per game tick.
            if(RotorSpec.of(item(0))!=sampledRotor || sampledFacing!=facing() || sampledRotor==null) return 0;
            int spent=drawTick==level().getGameTime()?naturalDrawn:0;
            int n=Math.min(amount,Math.max(0,limit-spent));
            if(!simulate && n>0) { if(drawTick!=level().getGameTime()) {drawTick=level().getGameTime();naturalDrawn=0;} naturalDrawn+=n; }
            return n;
        }
        int spent=drawTick==level().getGameTime()?naturalDrawn:0;
        int n=Math.min(amount,Math.min(buffer,Math.max(0,limit-spent)));
        if(!simulate && n>0) {
            if(drawTick!=level().getGameTime()) {drawTick=level().getGameTime();naturalDrawn=0;}
            naturalDrawn+=n;buffer-=n; unit.setChanged();
        }
        return n;
    }
    int drawHeat(Direction side,int amount,boolean simulate) {
        if(spec()!=PowerUnitSpec.ELECTRIC_HEAT || side!=facing() || amount<=0 || level()==null || level().isClientSide() || unit.isRemoved()) return 0;
        int n=Math.min(amount,heatBuffer);
        if(!simulate) {
            heatBuffer-=n;
            heatDrawn=n;
            if(n>0) unit.setChanged();
        }
        return n;
    }
    private void electricHeatTick() {
        unit.dischargeBattery(0,4);
        int target=count("coil",1,11)*10;
        if(target<=heatBuffer) return;
        int generated=(int)Math.min(unit.internalEnergy(),target-heatBuffer);
        if(generated>0) {
            unit.spendInternal(generated);
            heatBuffer+=generated;
            unit.setChanged();
        }
        unit.setActive(generated>0);
    }
    private void electricKineticTick() {
        unit.dischargeBattery(0,4);
        // An external KU consumer can request a non-multiple of four. Keep the prepaid
        // fraction, rather than rounding it away or drawing an extra EU on every refill.
        int room=1000-buffer;
        if(room<=1) {unit.setActive(false);return;}
        int fromCredit=Math.min(room,conversionCredit);
        int fromEu=(int)Math.min(unit.internalEnergy(),(room-fromCredit+3)/4);
        int converted=Math.min(room-fromCredit,fromEu*4);
        conversionCredit=conversionCredit-fromCredit+fromEu*4-converted;
        if(fromEu>0) unit.spendInternal(fromEu);
        buffer+=fromCredit+converted;
        if(fromCredit+converted>0) unit.setChanged();
        unit.setActive(fromCredit+converted>0);
    }
    private int requestHeat(int limit,boolean excludeFront) {
        int got=0;
        for(Direction side:Direction.values()) {
            if(got>=limit) break;
            if(excludeFront && side==facing() || !level().hasChunkAt(pos().relative(side))) continue;
            if(level().getBlockEntity(pos().relative(side)) instanceof HeatSource source)
                got+=source.drawHeat(side.getOpposite(),limit-got,false);
        }
        return got;
    }
    void tick() {
        long now=level().getGameTime(); if(tick==now) return; tick=now;
        switch(spec()) {
            case MANUAL_KU -> unit.setActive(false);
            case ELECTRIC_KU -> electricKineticTick();
            case ELECTRIC_HEAT -> electricHeatTick();
            case WATER_KU, WIND_KU -> rotorTick(now);
            case STEAM_KU -> steamTick(now);
            case STIRLING_KU -> stirlingTick();
            case KINETIC_EU -> {
                lastEu=0; maxEu=availableEu();
                unit.setActive(maxEu>0); unit.emit(1);
            }
            case BOILER -> boilerTick();
            case CONDENSER -> condenserTick();
            default -> { }
        }
        if(!unit.isRemoved()) switch(spec()) {
            case STEAM_KU -> fluidUpgrades(1,2);
            case STIRLING_KU -> fluidUpgrades(4,7);
            case CONDENSER -> fluidUpgrades(3,4);
            default -> { }
        }
    }
    private void fluidUpgrades(int first,int end) {
        for(int i=first;i<end;i++) {
            var stack=item(i);
            if(stack.isEmpty()) continue;
            var kind=com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind.of(path(stack));
            if(!com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeProfiles.accepts(spec().id,kind))continue;
            var upgrade=com.shipovskijkorp.ic2modernadapter.reactor.ReactorPortUpgrade.of(path(stack),stack.getCount(),
                    com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks.electricData(stack).getByte("dir"));
            if(upgrade==null) {
                if(kind.directional()&&!kind.fluid()) itemUpgrade(stack,kind);
                continue;
            }
            for(Direction side:Direction.values()) {
                if(!upgrade.allows(side.get3DDataValue())||!level().hasChunkAt(pos().relative(side)))continue;
                var local=com.shipovskijkorp.ic2modernadapter.platform.PlatformServices.fluids(level(),pos(),side);
                var remote=com.shipovskijkorp.ic2modernadapter.platform.PlatformServices.fluids(level(),pos().relative(side),side.getOpposite());
                if(local==null||remote==null)continue;
                if(upgrade.pulling()) remote.moveTo(local,f->unit.acceptsFluid(0,f)||unit.acceptsFluid(1,f),upgrade.rate(),false);
                else if(outputAmount>0) local.moveTo(remote,f->f==outputFluid,upgrade.rate(),false,(f,n)->{
                    if(n>0 && (outputAmount==0||outputFluid==f)) {outputFluid=f;outputAmount=Math.min(spec().outputTankCapacity(),outputAmount+n);unit.setChanged();}
                });
            }
        }
    }
    private void itemUpgrade(ItemStack upgrade,com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind kind) {
        boolean pulling=kind.pulling();
        java.util.function.Predicate<ItemStack> filter=kind.advanced()?com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeFilter.predicate(upgrade,level().registryAccess()):s->true;
        int dir=com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks.electricData(upgrade).getByte("dir");
        int budget=1 << (2*Math.min(4,upgrade.getCount()-1));
        for(Direction side:Direction.values()) {
            if(dir>=1 && dir<=6 && dir!=side.get3DDataValue()+1 || !level().hasChunkAt(pos().relative(side))) continue;
            var remote=com.shipovskijkorp.ic2modernadapter.platform.PlatformServices.items(level(),pos().relative(side),side.getOpposite());
            if(remote==null) continue;
            int remaining=budget;
            if(pulling) {
                for(var resource:remote.resources()) {
                    if(remaining<=0) break;
                    if(!filter.test(resource))continue;
                    for(int slot:unit.getSlotsForFace(side)) {
                        if(remaining<=0) break;
                        if(!unit.canPlaceItemThroughFace(slot,resource,side)) continue;
                        var current=item(slot);
                        if(!current.isEmpty()&&!ArmorVersionSupport.same(current,resource)) continue;
                        int room=Math.min(PowerUnitBlockEntityBase.slotLimit(spec(),slot),resource.getMaxStackSize())-current.getCount();
                        int request=Math.min(room,remaining);
                        if(request<=0) continue;
                        var got=remote.extract(resource,request,false);
                        if(got.isEmpty()) continue;
                        // The common storage contract guarantees resource identity and bounds.
                        add(slot,got); unit.setChanged(); remaining-=got.getCount();
                    }
                }
            } else {
                for(int slot:unit.getSlotsForFace(side)) {
                    if(remaining<=0) break;
                    var current=item(slot);
                    if(current.isEmpty()||!filter.test(current)||!unit.canTakeItemThroughFace(slot,current,side)) continue;
                    int count=Math.min(remaining,current.getCount());
                    var rest=remote.insert(current.copyWithCount(count),false);
                    int moved=count-rest.getCount();
                    if(moved>0) {current.shrink(moved);unit.setChanged();remaining-=moved;}
                }
            }
        }
    }
    private com.shipovskijkorp.ic2modernadapter.kinetic.KineticSource connected() {
        if(level()==null || !level().hasChunkAt(pos().relative(facing()))) return null;
        var be=level().getBlockEntity(pos().relative(facing()));
        return be instanceof com.shipovskijkorp.ic2modernadapter.kinetic.KineticSource source?source:null;
    }
    int availableEu() {
        var source=connected(); if(source==null || level().isClientSide()) return 0;
        Direction side=facing().getOpposite(); return (int)Math.min(Integer.MAX_VALUE,UtilityRules.euFromHeat(source.drawKinetic(side,source.kineticBandwidth(side),true),.25*com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.generator("Kinetic")));
    }
    int drawEu(long amount,boolean simulate) {
        var source=connected(); if(source==null || amount<=0) return 0;
        int eu=(int)Math.min(amount,availableEu()); if(eu<=0) return 0;
        if(simulate) return eu;
        double ratio=.25*com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.generator("Kinetic");
        int consumed=(int)Math.min(eu,UtilityRules.euFromHeat(source.drawKinetic(facing().getOpposite(),UtilityRules.heatForEu(eu,ratio),false),ratio));
        lastEu+=consumed; return consumed;
    }
    private void rotorTick(long now) {
        RotorSpec rotor=RotorSpec.of(item(0));
        boolean water=spec()==PowerUnitSpec.WATER_KU;
        int interval=water?20:32;
        boolean ocean=water && level().getBiome(pos()).is(BiomeTags.IS_OCEAN);
        boolean river=water && level().getBiome(pos()).is(BiomeTags.IS_RIVER);
        int diameter=rotor==null?0:water && !ocean?(rotor.diameter+1)*2/3:rotor.diameter;
        boolean changed=sampledRotor!=rotor || sampledFacing!=facing() || sampledOcean!=ocean || sampledRiver!=river;
        if(changed) {
            sampledRotor=rotor; sampledFacing=facing(); sampledOcean=ocean; sampledRiver=river;
            if(water && (ocean||river)) coastDistance=biomeDistance();
        }
        if(water && !ocean && !river) { rotorStatus=4; offer=0; rotation=0; }
        else if(rotor==null || water && !rotor.acceptsWater()) { rotorStatus=1; offer=0; rotation=0; }
        else if(changed || now%interval==Math.floorMod(pos().asLong(),interval)) {
            int clearance=space(diameter,1,water,true);
            if(clearance!=0) {rotorStatus=2; offer=0; rotation=0; wind=0; obstructions=clearance;}
            else {
                int width=4*(diameter/2)+1, section=width*width;
                obstructions=space(diameter,diameter*3,water,false);
                if(obstructions>0 && obstructions<=(diameter+1)/2) obstructions=0;
                if(obstructions<0) {rotorStatus=water?0:3;wind=0;offer=0;rotation=0;}
                else {
                    double factor=Math.max(0,1-Math.pow(obstructions/(double)section,2));
                    if(water) {
                        int distance=coastDistance;
                        double flow;
                        if(ocean) {
                            double tide=Math.sin(level().getDayTime()*Math.PI/6000.0); tide*=Math.abs(tide);
                            rotation=(float)(tide*distance/100.0*factor);
                            flow=(int)((int)(rotation*3000)*rotor.efficiency);
                            if(rightFacing)rotation=-rotation;
                        } else {
                            rotation=Math.max(20,Math.min(50,distance))/50f;
                            flow=(int)((int)(rotation*1000)*rotor.efficiency*(1-.3f*level().random.nextFloat()-.1f*obstructions/section));
                            if(facing()==Direction.EAST||facing()==Direction.NORTH)rotation=-rotation;
                        }
                        offer=(int)Math.abs((float)flow*.2f*com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.kinetic("water")); rotorStatus=0;
                        if(!changed || now%interval==Math.floorMod(pos().asLong(),interval)) wear(ocean?2:1);
                    } else {
                        wind=WindField.sample(level(),pos().getY())*factor;
                        rotation=(float)Math.max(0,Math.min(2,(wind-rotor.minWind)/rotor.maxWind));
                        offer=wind>=rotor.minWind?(int)(wind*10*rotor.efficiency*com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.kinetic("wind")):0;
                        rotorStatus=wind<rotor.minWind?3:wind>rotor.maxWind?5:0;
                        if((!changed || now%interval==Math.floorMod(pos().asLong(),interval)) && wind>=rotor.minWind) wear(rotorStatus==5?4:1);
                    }
                }
            }
        }
        if(item(0).isEmpty()) {rotor=null; diameter=0; offer=0; rotation=0; rotorStatus=water&&!ocean&&!river?4:1;}
        unit.setActive(rotor!=null && (rotorStatus==0 || rotorStatus==3 || rotorStatus==5));
        int mat=rotor==null?-1:rotor.ordinal();
        if(mat!=visualMaterial || diameter!=visualDiameter || Math.abs(rotation-visualSpeed)>.0001f) {
            visualMaterial=mat; visualDiameter=diameter; visualSpeed=rotation;
            var state=unit.getBlockState(); level().sendBlockUpdated(pos(),state,state,2);
        }
    }
    private void wear(int amount) {
        var stack=item(0); if(!stack.isDamageableItem()) return;
        int next=stack.getDamageValue()+amount;
        if(next>=stack.getMaxDamage()) unit.setItem(0,ItemStack.EMPTY);
        else {stack.setDamageValue(next);unit.setChanged();}
    }
    private int space(int diameter,int length,boolean water,boolean plane) {
        int half=diameter/2*(plane?1:2), count=0;
        Direction face=facing(); if(!face.getAxis().isHorizontal()) return -1;
        Direction right=face.getClockWise();
        // Never load chunks to compute a rotor's clearance. Unknown space is not treated as clear.
        for(int y=-half;y<=half;y++) for(int x=-half;x<=half;x++) {
            boolean blocked=false;
            for(int z=plane?1:-length;z<=length;z++) {
                var p=pos().relative(face,z).relative(right,x).offset(0,y,0);
                if(level().isOutsideBuildHeight(p)) {if(water){blocked=true;if(plane)return 1;}continue;}
                if(!level().hasChunkAt(p)) return -2;
                var state=level().getBlockState(p);
                if(water?state.is(Blocks.WATER)&&state.getFluidState().isSource():state.isAir()) continue;
                blocked=true;
                if(!plane && !p.equals(pos()) && PowerUnitSpec.from(state)==spec()) return -1;
                if(plane) return 1;
            }
            if(blocked) count++;
        }
        return count;
    }
    private int biomeDistance() {
        for(int i=1;i<200;i++) for(Direction side:new Direction[]{facing(),facing().getOpposite()}) {
            var p=pos().relative(side,i);
            var biome=level().hasChunkAt(p)?level().getBiome(p):((net.minecraft.server.level.ServerLevel)level()).getUncachedNoiseBiome(
                    net.minecraft.core.QuartPos.fromBlock(p.getX()), net.minecraft.core.QuartPos.fromBlock(p.getY()), net.minecraft.core.QuartPos.fromBlock(p.getZ()));
            if(!biome.is(BiomeTags.IS_OCEAN)&&!biome.is(BiomeTags.IS_RIVER)) {rightFacing=side==facing();return i;}
        }
        rightFacing=true;return 200;
    }
    private int distribute(Fluid fluid,int amount) {
        if(fluid==Fluids.EMPTY)return 0;
        int remaining=amount;
        for(Direction side:Direction.values()) {
            if(remaining<=0 || !level().hasChunkAt(pos().relative(side)))continue;
            var target=com.shipovskijkorp.ic2modernadapter.platform.PlatformServices.fluids(level(),pos().relative(side),side.getOpposite());
            if(target!=null)remaining-=target.insert(fluid,remaining,false);
        }
        return amount-remaining;
    }
    private void ventSteam() {
        if(level().random.nextInt(10)==0)com.shipovskijkorp.ic2modernadapter.reactor.ReactorMeltdown.heatBurst((net.minecraft.server.level.ServerLevel)level(),pos(),1,1F);
    }
    private void steamTick(long now) {
        buffer=0; offer=0; venting=false;
        if(outputAmount<1000) steamBlocked=false;
        if(!"steam_turbine".equals(path(item(0))) || unit.tankAmount()<=0 || steamBlocked) {
            steamThrottled=outputAmount>0; unit.setActive(false); return;
        }
        boolean hot=unit.tankFluid()==fluid("superheated_steam");
        int amount=unit.tankAmount();
        unit.consumeFluid(amount);
        int condensate=SteamLoopAccounting.turbineCondensation(amount,hot);
        condensation+=condensate;
        int exhaust=amount-condensate;
        // Hot exhaust can drive a second turbine. Ordinary steam is intended for the condenser.
        int moved=0;
        for(Direction side:Direction.values()) {
            if(moved>=exhaust || !level().hasChunkAt(pos().relative(side))) continue;
            if(level().getBlockEntity(pos().relative(side)) instanceof PowerUnitBlockEntityBase other
                    && (other.spec()==PowerUnitSpec.CONDENSER || hot && other.spec()==PowerUnitSpec.STEAM_KU))
                moved+=other.fill(fluid("steam"),exhaust-moved,false);
        }
        venting=moved<exhaust;if(venting)ventSteam();
        steamThrottled=outputAmount>0;
        offer=SteamLoopAccounting.turbineOffer(amount,hot,outputAmount,(float)GeneralConfig.kinetic("steam"));
        buffer=offer;
        // In the reference, the turbine is a nondamageable crafting subtype: damage() is a no-op.
        if(condensation>=SteamLoopAccounting.STEAM_PER_WATER) {
            int water=fillTurbineWater(fluid("distilled_water"),1,false);
            if(water==1) condensation-=SteamLoopAccounting.STEAM_PER_WATER;
            else steamBlocked=true;
        }
        unit.setActive(true); unit.setChanged();
    }
    private void stirlingTick() {
        fillContainer(0,1); emptyOutput(2,3);
        heatBuffer=Math.min(1000,heatBuffer+requestHeat(1000-heatBuffer,true));
        Fluid hot=hotFor(unit.tankFluid()); int hu=huPerMb(unit.tankFluid());
        int groups=0;
        if(hot!=Fluids.EMPTY && hu>0 && (outputAmount==0 || outputFluid==hot)) {
            int maxLiquid=Math.min(unit.tankAmount(),2000-outputAmount);
            // Four HU per group: three to mechanical work (4 KU/HU), one to the coolant.
            if(buffer<2000) {
                // Experimental limits the number of groups with the three mechanical shares,
                // before applying the 4 KU/HU multiplier. Its nominal KU buffer can overshoot.
                groups=Math.min(heatBuffer/4,Math.min((2000-buffer)/3,Math.max(0,maxLiquid*hu-liquidHeat)));
                if(groups>0) {buffer+=groups*12; heatBuffer-=groups*4; liquidHeat+=groups;}
                int convert=Math.min(maxLiquid,liquidHeat/hu);
                if(convert>0) {unit.consumeFluid(convert); outputFluid=hot; outputAmount+=convert; liquidHeat-=convert*hu;}
            }
        }
        unit.setActive(groups>0);unit.setChanged();
    }
    private double ambientTemperature() {
        float base=level().getBiome(pos()).value().getBaseTemperature();
        return base<=.15f?0:base>=1.0f?45:25;
    }
    private boolean boilerHeat(float delta) {
        temperature=(float)temperature+delta*.0005f;
        if(temperature<=500) return true;
        var world=(net.minecraft.server.level.ServerLevel)level();
        BlockPos at=pos();world.setBlockAndUpdate(at,Blocks.AIR.defaultBlockState());
        com.shipovskijkorp.ic2modernadapter.reactor.ReactorMeltdown.heatBurst(world,at,10,.01F);
        return false;
    }
    private void boilerTick() {
        float ambient=(float)ambientTemperature();
        temperature=Math.max(ambient,(float)temperature);outputSteam=0;boilerOutput=Fluids.EMPTY;
        inputHeat=calcification>=100000?0:requestHeat(1200,false);
        if(inputHeat<=0) {
            temperature=Math.max(ambient,(float)temperature-.01f);unit.setActive(false);unit.setChanged();return;
        }
        int feedAmount=Math.min(feed,unit.tankAmount());
        if(feedAmount<=0) {
            if(boilerHeat(inputHeat)) {unit.setActive(true);unit.setChanged();}
            return;
        }
        float pressureFactor=pressure/220f*100f;
        float target=100f+pressureFactor*2.74f, cost=100f+pressureFactor;
        float deficit=target-(float)temperature, remaining=inputHeat;
        if(deficit>.0001f) {
            int warm=(int)Math.ceil(deficit/.0005f);
            if(inputHeat<=warm) {
                if(!boilerHeat(inputHeat)) return;
                if(pressure==0 && temperature<99.9999f) {
                    boilerOutput=unit.tankFluid();outputSteam=feedAmount;
                    unit.consumeFluid(distribute(boilerOutput,feedAmount));
                }
                unit.setActive(true);unit.setChanged();return;
            }
            if(!boilerHeat(warm)) return;
            remaining-=warm;deficit=target-(float)temperature;
        }
        float reserve=Math.min(-deficit/.0005f,1200-inputHeat);
        int boiling=Math.max(0,Math.min(feedAmount,(int)((remaining+reserve)/cost)));
        remaining-=boiling*cost;
        if(remaining<0) {
            temperature=Math.max(ambient,(float)temperature+remaining*.0005f);
            deficit=target-(float)temperature;
        }
        int cooling=deficit<=-.1001f?Math.min(Math.min(feedAmount,20),(int)(-deficit/.1f)):0;
        temperature=Math.max(ambient,(float)temperature-cooling*.1f);
        if(remaining>0 && !boilerHeat(remaining)) return;
        int consumed=Math.max(boiling,cooling);
        if(consumed>0) {
            Fluid source=unit.tankFluid();unit.consumeFluid(consumed);
            if(source==Fluids.WATER)calcification=Math.min(100000,calcification+consumed);
            if(boiling>0) {
                boilerOutput=fluid(temperature>=373.9999f?"superheated_steam":"steam");outputSteam=boiling*SteamLoopAccounting.STEAM_PER_WATER;
                int lost=outputSteam-distribute(boilerOutput,outputSteam);
                if(lost>0) {
                    if(level().random.nextInt(10)==0)com.shipovskijkorp.ic2modernadapter.reactor.ReactorMeltdown.heatBurst((net.minecraft.server.level.ServerLevel)level(),pos(),1,1F);
                    else if(lost>=SteamLoopAccounting.STEAM_PER_WATER)unit.fill(source,lost/SteamLoopAccounting.STEAM_PER_WATER,false);
                }
            }
        }
        if(!unit.isRemoved()) {unit.setActive(true);unit.setChanged();}
    }
    private void condenserTick() {
        unit.dischargeBattery(0,unit.getSinkTier()); emptyOutput(1,2);
        int vents=count("heat_vent",4,8);
        boolean active=unit.tankAmount()>0;
        if(outputAmount<=1000-SteamLoopAccounting.CONDENSER_BATCH_WATER) {
            if(progress>=SteamLoopAccounting.CONDENSER_BATCH_STEAM) {
                outputFluid=fluid("distilled_water");
                outputAmount+=SteamLoopAccounting.CONDENSER_BATCH_WATER;
                progress-=SteamLoopAccounting.CONDENSER_BATCH_STEAM;
            }
            if(unit.tankAmount()>0 && unit.internalEnergy()>=vents*2L) {
                int drain=Math.min(unit.tankAmount(),100+100*vents);
                unit.spendInternal(vents*2L);unit.consumeFluid(drain);progress+=drain;
            }
        }
        unit.setActive(active);unit.setChanged();
    }
    private void fillContainer(int input,int output) {
        var result=PowerUnitBlockEntityBase.containerFuel(item(input)); if(result==null) return;
        if(unit.fill(result.fluid(),result.amount(),true)!=result.amount() || !canStack(output,result.remainder())) return;
        unit.fill(result.fluid(),result.amount(),false);item(input).shrink(1);add(output,result.remainder());unit.setChanged();
    }
    private void emptyOutput(int input,int output) {
        if(outputAmount<=0) return;
        String id=outputFluid==Fluids.WATER?"water":BuiltInRegistries.FLUID.getKey(outputFluid).getPath();
        var result=CannerFluidContainers.fill(item(input),Ic2FluidKind.byKey(id),outputAmount);
        if(result==null || result.filledContainer().isEmpty() || !canStack(output,result.filledContainer())) return;
        drainOutput(outputFluid,result.amountMb(),false);item(input).shrink(1);add(output,result.filledContainer());unit.setChanged();
    }
    private boolean canStack(int slot,ItemStack result) {
        var current=item(slot); return result.isEmpty() || current.isEmpty() || ArmorVersionSupport.same(current,result) && current.getCount()+result.getCount()<=current.getMaxStackSize();
    }
    private void add(int slot,ItemStack result) {if(result.isEmpty())return; if(item(slot).isEmpty())unit.setItem(slot,result.copy());else item(slot).grow(result.getCount());}
    int fillTurbineWater(Fluid fluid,int amount,boolean simulate) {
        if(spec()!=PowerUnitSpec.STEAM_KU || unit.isRemoved() || amount<=0 || !acceptsTurbineWater(fluid)
                || outputAmount>0 && outputFluid!=fluid) return 0;
        int n=Math.min(amount,1000-outputAmount);
        if(n>0 && !simulate) {outputFluid=fluid;outputAmount+=n;unit.setChanged();}
        return n;
    }
    static boolean acceptsTurbineWater(Fluid fluid) {return fluid!=Fluids.EMPTY && (fluid==Fluids.WATER || fluid==fluid("distilled_water"));}
    int drainOutput(Fluid fluid,int amount,boolean simulate) {
        if(unit.isRemoved() || amount<=0 || fluid==Fluids.EMPTY || fluid!=outputFluid) return 0;
        int n=Math.min(amount,outputAmount); if(!simulate && n>0) {outputAmount-=n;if(outputAmount==0)outputFluid=Fluids.EMPTY;unit.setChanged();}return n;
    }
    int outputAmount() {return outputAmount;}
    Fluid outputFluid() {return outputFluid;}
    void restoreOutput(Fluid f,int n) {outputFluid=f;outputAmount=n;}
    int rotorStatus() {return rotorStatus;}
    int obstructions() {return obstructions;}
    double wind() {
        if(spec()==PowerUnitSpec.WIND_KU && sampledRotor!=null && obstructions>=0 && rotorStatus!=2) {
            int width=4*(sampledRotor.diameter/2)+1;
            return WindField.sample(level(),pos().getY())*Math.max(0,1-Math.pow(obstructions/(double)(width*width),2));
        }
        return wind;
    }
    int diameter() {return visualDiameter;}
    int material() {return visualMaterial;}
    float speed() {return visualSpeed;}
    int data(int index) {
        return switch(index) {
            case 8 -> switch(spec()) {case ELECTRIC_KU,STIRLING_KU,MANUAL_KU -> buffer;case KINETIC_EU -> maxEu;case CONDENSER -> progress;default -> offer;};
            case 9 -> spec()==PowerUnitSpec.KINETIC_EU?lastEu:spec()==PowerUnitSpec.ELECTRIC_KU?count("electric_motor",1,11)*100:spec()==PowerUnitSpec.ELECTRIC_HEAT?count("coil",1,11)*10:rotorStatus;
            case 10 -> outputAmount;
            case 11 -> BuiltInRegistries.FLUID.getId(spec()==PowerUnitSpec.BOILER?boilerOutput:outputFluid);
            case 12 -> pressure; case 13 -> feed; case 14 -> (int)Math.round(temperature*10); case 15 -> calcification; case 16 -> inputHeat; case 17 -> outputSteam;
            case 18 -> (venting?1:0)|(steamThrottled?2:0)|(steamBlocked?4:0)|(unit.getBlockState().getValue(com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock.ACTIVE)?8:0);
            case 19 -> spec()==PowerUnitSpec.ELECTRIC_HEAT?heatDrawn:0;
            default -> 0;
        };
    }
    void adjust(int button) {
        if(spec()!=PowerUnitSpec.BOILER) return;
        switch(button) {case 0 -> pressure=Math.max(0,pressure-1);case 1 -> pressure=Math.min(300,pressure+1);case 2 -> pressure=Math.max(0,pressure-10);case 3 -> pressure=Math.min(300,pressure+10);case 4 -> feed=Math.max(0,feed-1);case 5 -> feed=Math.min(1000,feed+1);case 6 -> feed=Math.max(0,feed-10);case 7 -> feed=Math.min(1000,feed+10);case 8 -> pressure=Math.max(0,pressure-100);case 9 -> pressure=Math.min(300,pressure+100);case 10 -> feed=Math.max(0,feed-100);case 11 -> feed=Math.min(1000,feed+100);case 12 -> feed=Math.max(0,feed-1000);case 13 -> feed=Math.min(1000,feed+1000);default -> {return;}}
        unit.setChanged();
    }
    void save(CompoundTag tag) {
        if(spec()==PowerUnitSpec.ELECTRIC_KU || spec()==PowerUnitSpec.MANUAL_KU || spec()==PowerUnitSpec.STIRLING_KU) tag.putInt("ku",buffer);
        tag.putInt("kuCredit",conversionCredit);
        tag.putBoolean("steamBlocked",steamBlocked);
        tag.putInt("condensation",condensation); tag.putInt("hu",heatBuffer); tag.putInt("liquidHeat",liquidHeat); tag.putInt("condenseProgress",progress);
        tag.putInt("outputAmount",outputAmount);tag.putString("outputFluid",BuiltInRegistries.FLUID.getKey(outputFluid).toString());
        tag.putInt("pressure",pressure);tag.putInt("feed",feed);tag.putInt("calcification",calcification);tag.putDouble("temperature",temperature);
    }
    void load(CompoundTag tag) {
        buffer=Math.max(0,Math.min(spec()==PowerUnitSpec.STIRLING_KU?4250:1000,tag.getInt("ku")));
        conversionCredit=Math.max(0,Math.min(3,tag.getInt("kuCredit")));
        steamBlocked=tag.getBoolean("steamBlocked");
        condensation=Math.max(0,tag.getInt("condensation"));heatBuffer=Math.max(0,Math.min(spec()==PowerUnitSpec.ELECTRIC_HEAT?100:1000,tag.getInt("hu")));
        liquidHeat=Math.max(0,Math.min(19,tag.getInt("liquidHeat")));progress=Math.max(0,Math.min(10500,tag.getInt("condenseProgress")));
        var id=ResourceLocation.tryParse(tag.getString("outputFluid"));outputFluid=id==null?Fluids.EMPTY:BuiltInRegistries.FLUID.get(id);
        outputAmount=outputFluid==Fluids.EMPTY?0:Math.max(0,Math.min(spec().outputTankCapacity(),tag.getInt("outputAmount")));if(outputAmount==0)outputFluid=Fluids.EMPTY;
        pressure=Math.max(0,Math.min(300,tag.getInt("pressure")));feed=Math.max(0,Math.min(1000,tag.getInt("feed")));calcification=Math.max(0,Math.min(100000,tag.getInt("calcification")));
        temperature=tag.contains("temperature")?Math.max(0,Math.min(500,tag.getDouble("temperature"))):25;if(!Double.isFinite(temperature))temperature=25;
    }
    CompoundTag visualTag() {var tag=new CompoundTag();tag.putBoolean("rotorVisual",true);tag.putInt("material",visualMaterial);tag.putInt("diameter",visualDiameter);tag.putFloat("speed",visualSpeed);return tag;}
    void loadVisual(CompoundTag tag) {visualMaterial=tag.getInt("material");visualDiameter=tag.getInt("diameter");visualSpeed=tag.getFloat("speed");}
}
