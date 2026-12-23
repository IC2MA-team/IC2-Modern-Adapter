package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageItemHooks;
import com.shipovskijkorp.ic2modernadapter.machine.MachinePlatform;
import com.shipovskijkorp.ic2modernadapter.menu.PlayerInventoryLayout;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Hand-held analyzer inventory; the physical tool must remain in the opening hand. */
public final class CropAnalyzerMenu extends AbstractContainerMenu {
    private final SimpleContainer slotsData=new SimpleContainer(3);
    private final Inventory inventory;
    private final ItemStack analyzer;
    private final int lockedIndex;
    public CropAnalyzerMenu(int id,Inventory inv){this(id,inv,ItemStack.EMPTY,-1);}
    public CropAnalyzerMenu(int id,Inventory inv,ItemStack tool,int lockedIndex){
        super(MachinePlatform.cropAnalyzerMenuType(),id);inventory=inv;analyzer=tool;this.lockedIndex=lockedIndex;
        addSlot(new Slot(slotsData,0,8,7){@Override public boolean mayPlace(ItemStack s){return CropSeeds.read(s)!=null;}});
        addSlot(new Slot(slotsData,1,41,7){@Override public boolean mayPlace(ItemStack s){return false;}});
        addSlot(new Slot(slotsData,2,152,7){@Override public boolean mayPlace(ItemStack s){return EuStorageItemHooks.canDischarge(s,2);}});
        PlayerInventoryLayout.visit(8,141,(i,x,y)->addSlot(new Slot(inv,i,x,y){
            @Override public boolean mayPickup(Player p){return i!=CropAnalyzerMenu.this.lockedIndex;}
            @Override public boolean mayPlace(ItemStack s){return i!=CropAnalyzerMenu.this.lockedIndex;}
        }));
    }
    public CropSeeds.Seed seed(){
        var output=CropSeeds.read(slotsData.getItem(1));return output!=null?output:CropSeeds.read(slotsData.getItem(0));
    }
    @Override public boolean stillValid(Player p){
        return p.level().isClientSide()||lockedIndex>=0&&inventory.getItem(lockedIndex)==analyzer&&!analyzer.isEmpty();
    }
    @Override public void clicked(int index,int button,ClickType type,Player p){
        if(!p.level().isClientSide()&&(type==ClickType.SWAP&&button==lockedIndex||type==ClickType.THROW&&index>=3&&index<slots.size()&&slots.get(index).getItem()==analyzer))return;
        super.clicked(index,button,type,p);
    }
    @Override public void broadcastChanges(){
        Player p=inventory.player;
        if(!p.level().isClientSide()&&stillValid(p)){
            ItemStack battery=slotsData.getItem(2);
            long request=Math.max(0,Math.min(128,EuItemManager.capacity(analyzer)-EuItemManager.stored(analyzer)));
            if(request>0&&!battery.isEmpty()){
                long moved=EuStorageItemHooks.dischargeIntoStorage(battery,request,2,false);
                if(moved>0)EuItemManager.charge(analyzer,moved,2,true,false);
            }
            ItemStack input=slotsData.getItem(0);
            var seed=CropSeeds.read(input);
            if(seed!=null&&slotsData.getItem(1).isEmpty()){
                if(seed.scan()>=4){slotsData.setItem(1,input);slotsData.setItem(0,ItemStack.EMPTY);}
                else if(CropAnalyzerItem.charge(analyzer,p,CropAnalyzerItem.scanCost(seed.scan()))){
                    CropSeeds.write(input,new CropSeeds.Seed(seed.kind(),seed.genome(),seed.scan()+1));
                    if(seed.scan()+1==4){slotsData.setItem(1,input);slotsData.setItem(0,ItemStack.EMPTY);}
                }
            }
            inventory.setChanged();
        }
        super.broadcastChanges();
    }
    @Override public ItemStack quickMoveStack(Player p,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;Slot src=slots.get(index);
        if(!src.hasItem()||!src.mayPickup(p))return ItemStack.EMPTY;
        ItemStack stack=src.getItem(),original=stack.copy();
        boolean moved=index<3?moveItemStackTo(stack,3,slots.size(),true):
                slots.get(0).mayPlace(stack)?moveItemStackTo(stack,0,1,false):
                slots.get(2).mayPlace(stack)&&moveItemStackTo(stack,2,3,false);
        if(!moved)return ItemStack.EMPTY;
        if(stack.isEmpty())src.set(ItemStack.EMPTY);else src.setChanged();
        src.onTake(p,stack);return original;
    }
    @Override public void removed(Player player){super.removed(player);if(!player.level().isClientSide())clearContainer(player,slotsData);}
}
