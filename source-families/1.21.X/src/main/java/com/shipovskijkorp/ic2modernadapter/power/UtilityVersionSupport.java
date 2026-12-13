package com.shipovskijkorp.ic2modernadapter.power;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

final class UtilityVersionSupport {
    static ItemStack waterBottle(){return net.minecraft.world.item.alchemy.PotionContents.createItemStack(Items.POTION, net.minecraft.world.item.alchemy.Potions.WATER);}
    static boolean isWaterBottle(ItemStack stack){return stack.is(Items.POTION)&&stack.getOrDefault(net.minecraft.core.component.DataComponents.POTION_CONTENTS,net.minecraft.world.item.alchemy.PotionContents.EMPTY).is(net.minecraft.world.item.alchemy.Potions.WATER);}
    private UtilityVersionSupport(){}
}
