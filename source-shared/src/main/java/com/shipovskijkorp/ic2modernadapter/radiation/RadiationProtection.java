package com.shipovskijkorp.ic2modernadapter.radiation;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Optional IC2MA hook for armor from other mods. Implement on the wearable item. */
public interface RadiationProtection {
    boolean protectsFromRadiation(ItemStack stack, LivingEntity wearer, EquipmentSlot slot);
}
