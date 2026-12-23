package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.menu.PlayerInventoryLayout;
import com.shipovskijkorp.ic2modernadapter.menu.WideContainerData;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.ItemStack;

/** Native machine menu with the separate input/output and upgrade slots of both machines. */
public final class CropMachineMenu extends AbstractContainerMenu {
    private final Container machine;
    private final ContainerData data;
    private final boolean matron;
    public CropMachineMenu(MenuType<?> type,int id,Inventory inv,boolean matron){
        this(type,id,inv,matron,new SimpleContainer(CropMachineEntityBase.size(matron)),new SimpleContainerData(CropMachineEntityBase.DATA_COUNT));
    }
    public CropMachineMenu(MenuType<?> type,int id,Inventory inv,boolean matron,Container machine,ContainerData data){
        super(type,id);this.matron=matron;this.machine=machine;this.data=data;
        checkContainerSize(machine,CropMachineEntityBase.size(matron));checkContainerDataCount(data,CropMachineEntityBase.DATA_COUNT);
        if(matron){
            for(int i=0;i<7;i++)addSlot(slot(i,8+18*i,80));
            addSlot(slot(7,49,27));addSlot(slot(8,67,27));addSlot(slot(9,57,56));addSlot(slot(10,75,56));
        }else for(int i=0;i<15;i++)addSlot(slot(i,48+18*(i%5),17+18*(i/5)));
        addSlot(slot(CropMachineEntityBase.discharge(matron),matron?134:16,matron?80:53));
        for(int i=0;i<4;i++)addSlot(slot(CropMachineEntityBase.upgrades(matron)+i,152,(matron?26:8)+18*i));
        PlayerInventoryLayout.visit(8,matron?110:84,(i,x,y)->addSlot(new Slot(inv,i,x,y)));
        addDataSlots(new WideContainerData(data));machine.startOpen(inv.player);
    }
    private Slot slot(int i,int x,int y){return new Slot(machine,i,x,y){
        @Override public boolean mayPlace(ItemStack stack){
            int tier=1;for(int n=CropMachineEntityBase.upgrades(matron);n<machine.getContainerSize();n++)
                if(IC2Stacks.path(machine.getItem(n)).equals("transformer_upgrade"))tier+=machine.getItem(n).getCount();
            return CropMachineEntityBase.accepts(matron,i,stack,tier);
        }
    };}
    public boolean matron(){return matron;}
    public int energy(){return data.get(0);}
    public int capacity(){return Math.max(1,data.get(1));}
    public int water(){return data.get(2);}
    public int weedEx(){return data.get(3);}
    @Override public boolean stillValid(Player p){return machine.stillValid(p);}
    @Override public void removed(Player p){super.removed(p);machine.stopOpen(p);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(index<0||index>=slots.size())return ItemStack.EMPTY;Slot src=slots.get(index);
        if(!src.hasItem()||!src.mayPickup(player))return ItemStack.EMPTY;
        ItemStack original=src.getItem().copy(), stack=src.getItem();int end=machine.getContainerSize();
        boolean moved=false;
        if(index<end)moved=moveItemStackTo(stack,end,slots.size(),true);
        else{
            int d=CropMachineEntityBase.discharge(matron);
            if(slots.get(d).mayPlace(stack))moved=moveItemStackTo(stack,d,d+1,false);
            if(!moved&&slots.get(d+1).mayPlace(stack))moved=moveItemStackTo(stack,d+1,end,false);
            if(!moved){
                if(matron){
                    if(slots.get(7).mayPlace(stack))moved=moveItemStackTo(stack,7,8,false);
                    else if(slots.get(9).mayPlace(stack))moved=moveItemStackTo(stack,9,10,false);
                    else if(slots.get(0).mayPlace(stack))moved=moveItemStackTo(stack,0,7,false);
                }else moved=moveItemStackTo(stack,0,15,false);
            }
        }
        if(!moved)return ItemStack.EMPTY;
        if(stack.isEmpty())src.set(ItemStack.EMPTY);else src.setChanged();
        if(stack.getCount()==original.getCount())return ItemStack.EMPTY;
        src.onTake(player,stack);return original;
    }
}
