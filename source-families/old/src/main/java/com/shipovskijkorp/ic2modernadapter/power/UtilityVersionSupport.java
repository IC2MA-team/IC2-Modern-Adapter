package com.shipovskijkorp.ic2modernadapter.power;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class UtilityVersionSupport {
    static ItemStack waterBottle(){return net.minecraft.world.item.alchemy.PotionUtils.setPotion(new ItemStack(Items.POTION), net.minecraft.world.item.alchemy.Potions.WATER);}
    static boolean isWaterBottle(ItemStack stack){return stack.is(Items.POTION)&&net.minecraft.world.item.alchemy.PotionUtils.getPotion(stack)==net.minecraft.world.item.alchemy.Potions.WATER;}
    private UtilityVersionSupport(){}
}
