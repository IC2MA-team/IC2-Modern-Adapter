package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir;
import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.machine.MachinePlatform;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineFluidPorts;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineTankView;
import com.shipovskijkorp.ic2modernadapter.upgrade.MachineUpgrades;
import java.util.List;
import java.util.stream.IntStream;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Shared 9 by 9 by 3 crop machines, using native EU and transactional fluid ports. */
public abstract class CropMachineEntityBase extends BlockEntity implements IEuEnergyStorage, WorldlyContainer, MenuProvider, MachineFluidPorts {
    public static final String HARVESTER="crop_harvester",MATRON="cropmatron";
    public static final int CAPACITY=CropMachineRules.CAPACITY,TANK_CAPACITY=CropMachineRules.TANK_CAPACITY,DATA_COUNT=4;
    public static final int WEED_INPUT=7,WEED_OUTPUT=8,WATER_INPUT=9,WATER_OUTPUT=10;
    private static final int[] HARVEST_SLOTS=IntStream.range(0,15).toArray();
    private static final int[] MATRON_INPUTS={0,1,2,3,4,5,6,WEED_INPUT,WATER_INPUT};
    private static final int[] MATRON_OUTPUTS={WEED_OUTPUT,WATER_OUTPUT};
    private final boolean matron;
    private final NonNullList<ItemStack> items;
    private long energy;
    private int water,weed,scan,tier=1,capacity=CAPACITY;
    private boolean registered;
    private final MachineTankView waterPort,weedPort;
    private final ContainerData data=new ContainerData(){
        @Override public int get(int i){return switch(i){case 0->(int)energy;case 1->capacity;case 2->water;case 3->weed;default->0;};}
        @Override public void set(int i,int v){}
        @Override public int getCount(){return DATA_COUNT;}
    };
    public static boolean isCropMachine(BlockState s){String p=MachineFacingBlock.path(s);return HARVESTER.equals(p)||MATRON.equals(p);}
    public static int discharge(boolean m){return CropMachineRules.discharge(m);}
    public static int upgrades(boolean m){return CropMachineRules.upgrades(m);}
    public static int size(boolean m){return CropMachineRules.size(m);}
    protected CropMachineEntityBase(BlockEntityType<?> type,BlockPos pos,BlockState state){
        super(type,pos,state);matron=MATRON.equals(MachineFacingBlock.path(state));items=NonNullList.withSize(size(matron),ItemStack.EMPTY);
        waterPort=new MachineTankView(this,TANK_CAPACITY,true,false,()->Fluids.WATER,()->water,(f,n)->water=clampTank(n),f->f==Fluids.WATER);
        weedPort=new MachineTankView(this,TANK_CAPACITY,true,false,this::weedFluid,()->weed,(f,n)->weed=clampTank(n),f->f==weedFluid());
    }
    private Fluid weedFluid(){return IC2ContentRegistries.fluid("weed_ex").get();}
    private static int clampTank(int n){return Math.max(0,Math.min(TANK_CAPACITY,n));}
    private String path(){return matron?MATRON:HARVESTER;}
    @Override public List<FluidReservoir> fluidPorts(){return matron?List.of(waterPort,weedPort):List.of();}
    public void serverTick(){
        if(level==null||level.isClientSide())return;
        if(!registered){registered=true;updateUpgrades();EuNetwork.invalidate(level,worldPosition);}
        long extracted=EuStorageItemHooks.dischargeIntoStorage(items.get(discharge(matron)),Math.max(0,capacity-energy),tier,false);
        if(extracted>0){energy+=extracted;setChanged();}
        if(matron){
            fillTank(WATER_INPUT,WATER_OUTPUT,Ic2FluidKind.WATER);
            fillTank(WEED_INPUT,WEED_OUTPUT,Ic2FluidKind.WEED_EX);
        }
        MachineUpgrades.tick(this,this,path(),upgrades(matron),4,matron?MATRON_INPUTS:new int[0],matron?MATRON_OUTPUTS:HARVEST_SLOTS);
        if(level.getGameTime()%10!=0)return;
        boolean active=energy>=(matron?31:21);
        if(active){
            energy--;
            var offset=CropMachineRules.offset(scan);scan=(scan+1)%CropMachineRules.SCAN_COUNT;
            BlockPos p=worldPosition.offset(offset.x(),offset.y(),offset.z());
            if(level.hasChunkAt(p)){
                if(level.getBlockEntity(p) instanceof CropPlotEntityBase crop){
                    if(matron)tend(crop);
                    else if(crop.optimalHarvest()&&hasHarvestRoom()){for(ItemStack drop:crop.harvest()){storeHarvest(drop);energy=CropMachineRules.afterHarvestStack(energy);}}
                }else if(matron&&water>0&&energy>=10){
                    BlockState soil=level.getBlockState(p);
                    if(soil.is(Blocks.FARMLAND)){
                        int fill=Math.min(water,7-soil.getValue(FarmBlock.MOISTURE));
                        if(fill>0){water-=fill;energy-=10;level.setBlock(p,soil.setValue(FarmBlock.MOISTURE,soil.getValue(FarmBlock.MOISTURE)+fill),3);}
                    }
                }
            }
            setChanged();
        }
        if(getBlockState().getValue(MachineFacingBlock.ACTIVE)!=active)
            level.setBlock(worldPosition,getBlockState().setValue(MachineFacingBlock.ACTIVE,active),Block.UPDATE_CLIENTS);
    }
    private void tend(CropPlotEntityBase crop){
        if(energy>=10&&crop.canFertilize()){
            for(int i=0;i<7;i++)if(!items.get(i).isEmpty()&&IC2Stacks.path(items.get(i)).equals("fertilizer")){
                if(crop.fertilize(false)){items.get(i).shrink(1);energy-=10;}break;
            }
        }
        if(energy>=10){int used=crop.irrigate(water);if(used>0){water-=used;energy-=10;}}
        if(energy>=10){int used=crop.applyWeedEx(weed,false);if(used>0){weed-=used;energy-=10;}}
    }
    private boolean hasHarvestRoom(){
        for(int i:HARVEST_SLOTS){var s=items.get(i);if(s.isEmpty()||s.getCount()<s.getMaxStackSize())return true;}return false;
    }
    private void storeHarvest(ItemStack drop){
        for(int i:HARVEST_SLOTS){
            if(drop.isEmpty())return;
            var target=items.get(i);
            if(target.isEmpty()){items.set(i,drop.copy());return;}
            if(ArmorVersionSupport.same(target,drop)){int move=Math.min(drop.getCount(),target.getMaxStackSize()-target.getCount());if(move>0){target.grow(move);drop.shrink(move);}}
        }
        if(!drop.isEmpty())Block.popResource(level,worldPosition,drop);
    }
    private void fillTank(int input,int output,Ic2FluidKind fluid){
        ItemStack stack=items.get(input);if(stack.isEmpty())return;
        int free=TANK_CAPACITY-(fluid==Ic2FluidKind.WATER?water:weed);if(free<=0)return;
        var drain=CannerFluidContainers.drain(stack.copyWithCount(1),free);
        if(drain==null||drain.fluid()!=fluid||drain.amountMb()<=0||drain.amountMb()>free)return;
        ItemStack remainder=drain.emptyContainer(),old=items.get(output);
        if(!remainder.isEmpty()&&!old.isEmpty()&&(!ArmorVersionSupport.same(old,remainder)||old.getCount()+remainder.getCount()>old.getMaxStackSize()))return;
        stack.shrink(1);if(!remainder.isEmpty()){if(old.isEmpty())items.set(output,remainder.copy());else old.grow(remainder.getCount());}
        if(fluid==Ic2FluidKind.WATER)water+=drain.amountMb();else weed+=drain.amountMb();setChanged();
    }
    private void updateUpgrades(){
        int nt=1,ns=CAPACITY;for(int i=upgrades(matron);i<items.size();i++){
            ItemStack stack=items.get(i);if(IC2Stacks.path(stack).equals("transformer_upgrade"))nt+=stack.getCount();
            if(IC2Stacks.path(stack).equals("energy_storage_upgrade"))ns+=10000*stack.getCount();
        }
        if(nt!=tier&&level!=null&&!level.isClientSide())EuNetwork.invalidate(level,worldPosition);
        tier=nt;capacity=ns;
    }
    @Override public long getEuStored(){return energy;}
    @Override public long getEuCapacity(){return capacity;}
    @Override public int getSinkTier(){return tier;}
    @Override public int getSourceTier(){return 0;}
    @Override public boolean canInsert(Direction side){return true;}
    @Override public boolean canExtract(Direction side){return false;}
    @Override public long extractEu(long amount,Direction side,boolean simulate){return 0;}
    @Override public long insertEu(long amount,Direction side,boolean simulate){
        long n=Math.max(0,Math.min(amount,capacity-energy));if(!simulate&&n>0){energy+=n;setChanged();}return n;
    }
    @Override public Component getDisplayName(){return getBlockState().getBlock().getName();}
    @Override public AbstractContainerMenu createMenu(int id,Inventory inv,Player player){return new CropMachineMenu(MachinePlatform.cropMachineMenuType(matron),id,inv,matron,this,data);}
    @Override public int getContainerSize(){return items.size();}
    @Override public boolean isEmpty(){return items.stream().allMatch(ItemStack::isEmpty);}
    @Override public ItemStack getItem(int slot){return items.get(slot);}
    @Override public ItemStack removeItem(int slot,int amount){var result=ContainerHelper.removeItem(items,slot,amount);if(!result.isEmpty())setChanged();return result;}
    @Override public ItemStack removeItemNoUpdate(int slot){return ContainerHelper.takeItem(items,slot);}
    @Override public void setItem(int slot,ItemStack stack){items.set(slot,stack);if(stack.getCount()>getMaxStackSize())stack.setCount(getMaxStackSize());setChanged();}
    @Override public boolean stillValid(Player player){return level!=null&&level.getBlockEntity(worldPosition)==this&&player.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64;}
    @Override public void clearContent(){items.clear();setChanged();}
    @Override public void setChanged(){updateUpgrades();super.setChanged();}
    public static boolean accepts(boolean matron,int slot,ItemStack stack,int tier){
        if(slot==discharge(matron))return EuStorageItemHooks.canDischarge(stack,tier);
        if(slot>=upgrades(matron)&&slot<size(matron))return MachineUpgrades.accepts(matron?MATRON:HARVESTER,stack);
        if(!matron)return slot>=0&&slot<15;
        if(slot>=0&&slot<7)return IC2Stacks.path(stack).equals("fertilizer");
        if(slot!=WATER_INPUT&&slot!=WEED_INPUT)return false;
        var liquid=CannerFluidContainers.drain(stack.copyWithCount(1));
        return liquid!=null&&liquid.fluid()==(slot==WATER_INPUT?Ic2FluidKind.WATER:Ic2FluidKind.WEED_EX);
    }
    @Override public boolean canPlaceItem(int slot,ItemStack stack){return accepts(matron,slot,stack,tier);}
    @Override public int[] getSlotsForFace(Direction side){return matron?(side==Direction.DOWN?MATRON_OUTPUTS:MATRON_INPUTS):HARVEST_SLOTS;}
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,Direction side){return matron?side!=Direction.DOWN&&accepts(true,slot,stack,tier):slot>=0&&slot<15;}
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side){return matron?side==Direction.DOWN&&(slot==WEED_OUTPUT||slot==WATER_OUTPUT):slot>=0&&slot<15;}
    protected NonNullList<ItemStack> contents(){return items;}
    protected void saveMachine(CompoundTag tag){tag.putLong("energy",energy);tag.putInt("water",water);tag.putInt("weedEx",weed);tag.putInt("scan",scan);}
    protected void loadMachine(CompoundTag tag){energy=Math.max(0,Math.min(Integer.MAX_VALUE,tag.getLong("energy")));water=clampTank(tag.getInt("water"));weed=clampTank(tag.getInt("weedEx"));scan=Math.floorMod(tag.getInt("scan"),CropMachineRules.SCAN_COUNT);updateUpgrades();registered=false;}
}
