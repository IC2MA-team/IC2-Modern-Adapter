package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;

/** Wearable utility armor with no vanilla durability or protection. */
public class FluidJetpackItem extends TranslatedArmorItem {
    public FluidJetpackItem(Properties properties) {
        super("jetpack", ModernArmorMaterials.electric("jetpack_biogas"), Type.CHESTPLATE, properties.stacksTo(1));
    }
    @Override public boolean isBarVisible(ItemStack stack) { return JetpackFuel.stored(stack) < JetpackFuel.CAPACITY; }
    @Override public int getBarWidth(ItemStack stack) { return (int) Math.round(13.0 * JetpackFuel.stored(stack) / JetpackFuel.CAPACITY); }
    @Override public int getBarColor(ItemStack stack) { return Mth.hsvToRgb(JetpackFuel.stored(stack) / (3F * JetpackFuel.CAPACITY), 1F, 1F); }
}
