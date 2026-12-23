package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.content.item.EuElectricItem;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public final class CropAnalyzerItem extends EuElectricItem {
    public static int scanCost(int level){return CropMachineRules.scanCost(level);}
    public CropAnalyzerItem(Properties properties){super("cropnalyzer",EuElectricItemSpec.CROPNALYZER,properties.stacksTo(1).rarity(net.minecraft.world.item.Rarity.UNCOMMON));}
    public static boolean charge(ItemStack stack,Player player,int cost){
        if(player.getAbilities().instabuild)return true;
        if(EuItemManager.discharge(stack,cost,Integer.MAX_VALUE,true,false,true)!=cost)return false;
        return EuItemManager.discharge(stack,cost,Integer.MAX_VALUE,true,false,false)==cost;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        ItemStack analyzer=player.getItemInHand(hand);
        if(!level.isClientSide()){
            int slot=hand==InteractionHand.MAIN_HAND?player.getInventory().selected:40;
            player.openMenu(new net.minecraft.world.SimpleMenuProvider((id,inventory,p)->new CropAnalyzerMenu(id,inventory,analyzer,slot),analyzer.getHoverName()));
        }
        return InteractionResultHolder.sidedSuccess(analyzer,level.isClientSide());
    }
}
