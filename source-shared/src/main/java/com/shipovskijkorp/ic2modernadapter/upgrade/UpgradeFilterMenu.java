package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.menu.WideContainerData;
import net.minecraft.core.NonNullList;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/** Server-authoritative ghost filter editor; copying a sample does not move or create an item. */
public final class UpgradeFilterMenu extends AbstractContainerMenu {
    public static final int WIDTH=220, HEIGHT=238, PLAYER_X=30, PLAYER_Y=156;
    private final Inventory inventory;
    private final ItemStack bound;
    private final InteractionHand hand;
    private final int locked;
    private final SimpleContainer ghosts=new SimpleContainer(UpgradeFilter.SIZE);
    private final int[] options;
    private int editing=-1, draft;

    public UpgradeFilterMenu(int id,Inventory inv){this(id,inv,clientStack(inv),clientHand(inv));}
    private static InteractionHand clientHand(Inventory inv){
        UpgradeKind kind=UpgradeKind.of(ContentIdentity.itemPath(inv.player.getMainHandItem()));
        return kind!=null&&kind.advanced()?InteractionHand.MAIN_HAND:InteractionHand.OFF_HAND;
    }
    private static ItemStack clientStack(Inventory inv){return inv.player.getItemInHand(clientHand(inv));}
    public UpgradeFilterMenu(int id,Inventory inv,ItemStack stack,InteractionHand hand){
        super(com.shipovskijkorp.ic2modernadapter.machine.MachinePlatform.upgradeFilterMenuType(),id);
        this.inventory=inv;this.bound=stack;this.hand=hand;
        this.locked=stack.isEmpty()?-1:hand==InteractionHand.MAIN_HAND?inv.selected:40;
        var tag=UpgradeFilter.read(stack);options=UpgradeFilter.settings(tag);
        var samples=UpgradeFilter.samples(tag,inv.player.level().registryAccess());
        for(int i=0;i<UpgradeFilter.SIZE;i++){
            ghosts.setItem(i,samples.get(i));
            addSlot(new Slot(ghosts,i,PLAYER_X+i*18,30){
                @Override public boolean mayPickup(Player player){return false;}
                @Override public boolean mayPlace(ItemStack stack){return false;}
            });
        }
        for(int row=0;row<3;row++)for(int col=0;col<9;col++)addPlayerSlot(9+row*9+col,PLAYER_X+col*18,PLAYER_Y+row*18);
        for(int col=0;col<9;col++)addPlayerSlot(col,PLAYER_X+col*18,PLAYER_Y+58);
        addDataSlots(new WideContainerData(new ContainerData(){
            public int get(int i){return options[i];}
            public void set(int i,int value){options[i]=value;}
            public int getCount(){return options.length;}
        }));
    }
    private void addPlayerSlot(int index,int x,int y){
        addSlot(new Slot(inventory,index,x,y){
            @Override public boolean mayPickup(Player player){return index!=locked;}
            @Override public boolean mayPlace(ItemStack stack){return index!=locked;}
        });
    }
    public int option(int i){return options[i];}
    @Override public boolean stillValid(Player player){
        if(player.level().isClientSide())return true;
        UpgradeKind kind=UpgradeKind.of(ContentIdentity.itemPath(bound));
        return kind!=null&&kind.advanced()&&!bound.isEmpty()&&player.getItemInHand(hand)==bound;
    }
    @Override public void clicked(int slot,int button,ClickType type,Player player){
        if(!stillValid(player))return;
        if(slot>=0&&slot<UpgradeFilter.SIZE){
            if(type==ClickType.PICKUP){
                ItemStack cursor=getCarried();
                ghosts.setItem(slot,button==1||cursor.isEmpty()?ItemStack.EMPTY:cursor.copyWithCount(1));
                save();
            }
            return;
        }
        if(type==ClickType.SWAP&&button==locked)return;
        if(slot>=UpgradeFilter.SIZE&&slot<slots.size()&&slots.get(slot).container==inventory&&slots.get(slot).getContainerSlot()==locked)return;
        super.clicked(slot,button,type,player);
    }
    @Override public boolean canDragTo(Slot slot){return slot.container!=ghosts && super.canDragTo(slot);}
    @Override public ItemStack quickMoveStack(Player player,int index){
        if(!stillValid(player)||index<UpgradeFilter.SIZE||index>=slots.size())return ItemStack.EMPTY;
        Slot slot=slots.get(index);if(!slot.hasItem()||!slot.mayPickup(player))return ItemStack.EMPTY;
        for(int i=0;i<UpgradeFilter.SIZE;i++)if(ghosts.getItem(i).isEmpty()){
            ghosts.setItem(i,slot.getItem().copyWithCount(1));save();break;
        }
        return ItemStack.EMPTY;
    }
    @Override public boolean clickMenuButton(Player player,int id){
        if(!stillValid(player))return false;
        if(id>=0&&id<=2){options[id]=(options[id]+1)%(id==UpgradeFilter.DATA?3:6);save();return true;}
        // Vanilla menu button IDs fit in a byte. A bounded digit protocol avoids loader-specific packets.
        if(id>=20&&id<24){editing=UpgradeFilter.DAMAGE_A+id-20;draft=0;return true;}
        if(id>=30&&id<=39&&editing>=UpgradeFilter.DAMAGE_A){draft=UpgradeFilterRules.appendDigit(draft,id-30);return true;}
        if(id==40&&editing>=UpgradeFilter.DAMAGE_A){options[editing]=draft;editing=-1;save();return true;}
        return false;
    }
    private void save(){
        if(inventory.player.level().isClientSide()||!stillValid(inventory.player))return;
        var samples=NonNullList.withSize(UpgradeFilter.SIZE,ItemStack.EMPTY);
        for(int i=0;i<samples.size();i++)samples.set(i,ghosts.getItem(i).copy());
        UpgradeFilter.write(bound,samples,options,inventory.player.level().registryAccess());inventory.setChanged();
    }
}
