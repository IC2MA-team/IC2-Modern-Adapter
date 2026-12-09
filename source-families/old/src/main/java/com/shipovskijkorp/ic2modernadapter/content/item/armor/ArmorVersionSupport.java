package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Small Minecraft-version bridge for stack comparison and durability. */
public final class ArmorVersionSupport {
    private ArmorVersionSupport() {}
    public static boolean same(ItemStack a, ItemStack b) { return ItemStack.isSameItemSameTags(a, b); }
    public static void treatEffects(LivingEntity entity, ItemStack helmet) {
        treat(entity, helmet, MobEffects.POISON, 10_000);
        treat(entity, helmet, MobEffects.WITHER, 25_000);
    }
    private static void treat(LivingEntity entity, ItemStack helmet, MobEffect effect, int base) {
        var active = entity.getEffect(effect);
        if (active == null) return;
        long cost = (long) base * (active.getAmplifier() + 1L);
        if (EuItemManager.canUse(helmet, cost) && entity.removeEffect(effect)) EuItemManager.use(helmet, cost, null);
    }
    public static void wear(ItemStack stack, LivingEntity entity, EquipmentSlot slot, int damage) {
        if (damage > 0) stack.hurtAndBreak(damage, entity, wearer -> wearer.broadcastBreakEvent(slot));
    }
}
