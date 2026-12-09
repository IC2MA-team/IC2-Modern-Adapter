package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

public final class QuantumArmorItem extends EuElectricArmorItem implements DyeableLeatherItem {
    public QuantumArmorItem(String path, ArmorMaterial material, Type type, Properties properties) {
        super(path, material, type, properties);
    }
    @Override public int getColor(ItemStack stack) {
        return hasCustomColor(stack) ? DyeableLeatherItem.super.getColor(stack) : 0xFFFFFF;
    }
}
