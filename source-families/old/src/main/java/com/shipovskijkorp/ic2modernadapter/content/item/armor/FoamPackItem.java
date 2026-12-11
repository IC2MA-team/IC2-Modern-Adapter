package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge;
import com.shipovskijkorp.ic2modernadapter.content.item.FoamRules;
import net.minecraft.world.item.ItemStack;

/** Wearable 80-bucket construction foam reservoir, without armor protection. */
public class FoamPackItem extends TranslatedArmorItem {
    public FoamPackItem(Properties properties) { super("cf_pack", LegacyArmorMaterials.electric("batpack"), Type.CHESTPLATE, properties.stacksTo(1)); }
    @Override public boolean isBarVisible(ItemStack stack) { return true; }
    @Override public int getBarWidth(ItemStack stack) { return Math.round(13F * FoamCharge.get(stack) / FoamRules.PACK_CAPACITY); }
    @Override public int getBarColor(ItemStack stack) { return 0xC0C0C0; }
}
