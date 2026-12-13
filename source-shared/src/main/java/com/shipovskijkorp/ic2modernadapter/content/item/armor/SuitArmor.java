package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.SpecElectricItem;
import net.minecraft.world.item.ItemStack;

/** Identity helpers for armor whose protection is calculated separately from vanilla attributes. */
public final class SuitArmor {
    private SuitArmor() {}
    public static boolean quantum(ItemStack stack, EuElectricItemSpec spec) {
        return !stack.isEmpty() && stack.getItem() instanceof SpecElectricItem electric && electric.spec() == spec;
    }
    public static boolean quantum(ItemStack stack) {
        return !stack.isEmpty() && stack.getItem() instanceof SpecElectricItem electric
                && electric.spec().itemPath().startsWith("quantum_");
    }
}
