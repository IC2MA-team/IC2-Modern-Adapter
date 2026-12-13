package com.shipovskijkorp.ic2modernadapter.explosive;

import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

public abstract class NukeBlockEntityBase extends ExplosiveBlockEntityBase implements MenuProvider, net.minecraft.world.Container {
    public static final int CORE=0,SHELL=1;
    protected final SimpleContainer inventory=new SimpleContainer(2) {
        @Override public boolean stillValid(Player player) {
            return level!=null && level.getBlockEntity(worldPosition)==NukeBlockEntityBase.this
                    && player.distanceToSqr(worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5)<=64;
        }
        @Override public boolean canPlaceItem(int slot,ItemStack stack) { return accepts(slot,stack); }
    };
    protected NukeBlockEntityBase(BlockPos pos,BlockState state) {
        super(IC2ContentRegistries.blockEntityType("nuke").get(),pos,state);
        inventory.addListener(c->setChanged());
    }
    public static boolean accepts(int slot,ItemStack stack) {
        String id=ContentIdentity.itemPath(stack);
        return slot==CORE?NukeRules.acceptsCore(id):slot==SHELL && id.equals("itnt");
    }
    public SimpleContainer inventory() { return inventory; }
    @Override public int getContainerSize() { return inventory.getContainerSize(); }
    @Override public boolean isEmpty() { return inventory.isEmpty(); }
    @Override public ItemStack getItem(int slot) { return inventory.getItem(slot); }
    @Override public ItemStack removeItem(int slot,int amount) { return inventory.removeItem(slot,amount); }
    @Override public ItemStack removeItemNoUpdate(int slot) { return inventory.removeItemNoUpdate(slot); }
    @Override public void setItem(int slot,ItemStack stack) { inventory.setItem(slot,stack); }
    @Override public boolean stillValid(Player player) { return inventory.stillValid(player); }
    @Override public boolean canPlaceItem(int slot,ItemStack stack) { return accepts(slot,stack); }
    @Override public void clearContent() { inventory.clearContent(); }

    public NukeRules.Charge charge() {
        ItemStack core=inventory.getItem(CORE),shell=inventory.getItem(SHELL);
        return NukeRules.charge(accepts(SHELL,shell)?shell.getCount():0,ContentIdentity.itemPath(core),core.getCount(),
                GeneralConfig.number("protection/nukeExplosionPowerLimit",60,0,NukeRules.MAX_BLAST));
    }
    @Override public Component getDisplayName() { return Component.translatable("ic2ma.te.nuke"); }
    @Override public AbstractContainerMenu createMenu(int id,Inventory playerInventory,Player player) {
        return new NukeMenu(id,playerInventory,this);
    }
}
