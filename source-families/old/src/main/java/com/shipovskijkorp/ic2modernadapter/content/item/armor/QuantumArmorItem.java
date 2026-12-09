package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import java.util.function.Function;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.DyeableLeatherItem;
import net.minecraft.world.item.ItemStack;

public final class QuantumArmorItem extends EuElectricArmorItem implements DyeableLeatherItem {
    public QuantumArmorItem(String path, ArmorMaterial material, Type type, Properties properties, Function<ItemStack, String> resolver) {
        super(path, material, type, properties, resolver);
    }
    @Override public int getColor(ItemStack stack) {
        return hasCustomColor(stack) ? DyeableLeatherItem.super.getColor(stack) : 0xFFFFFF;
    }
}
