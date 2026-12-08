package com.shipovskijkorp.ic2modernadapter.radiation;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.HazmatSuit;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;

/** Minecraft 1.20.1 radiation effect bridge. */
public final class RadiationPlatform {
    public static void applyTo(LivingEntity entity, int durationTicks, int amplifier) {
        if (durationTicks <= 0) {
            return;
        }
        if (HazmatSuit.hasCompleteSuit(entity)) return;
        entity.addEffect(new MobEffectInstance(radiation(), durationTicks, amplifier));
    }

    /** Treatment is paid by the worn quantum helmet, not by the hazmat suit. */
    public static void treatWithQuantumHelmet(LivingEntity entity, ItemStack helmet) {
        if (entity.level().isClientSide() || entity.getItemBySlot(EquipmentSlot.HEAD) != helmet) return;
        MobEffectInstance instance = entity.getEffect(radiation());
        if (instance == null) return;
        long cost = RadiationRules.quantumTreatmentCost(instance.getAmplifier());
        if (EuItemManager.canUse(helmet, cost) && EuItemManager.use(helmet, cost, null)) clear(entity);
    }

    public static MobEffectInstance snapshot(LivingEntity entity) {
        MobEffectInstance effect = entity.getEffect(radiation());
        return effect;
    }

    public static void restoreAfterMilk(LivingEntity entity, MobEffectInstance saved) {
        if (entity.getEffect(radiation()) == null) entity.addEffect(saved);
    }

    public static void clear(LivingEntity entity) {
        entity.removeEffect(radiation());
    }

    public static int reduceRadiationByIodine(LivingEntity entity, int availableTablets) {
        if (availableTablets <= 0) {
            return 0;
        }
        MobEffect effect = radiation();
        MobEffectInstance instance = entity.getEffect(effect);
        if (instance == null) {
            return 0;
        }

        int seconds = instance.getDuration() / 20;
        int amount = Math.min(availableTablets, seconds);
        if (amount <= 0) {
            return 0;
        }

        int remainingSeconds = seconds - amount;
        entity.removeEffect(effect);
        if (remainingSeconds > 0) {
            entity.addEffect(new MobEffectInstance(effect, remainingSeconds * 20));
        }
        return amount;
    }

    private static MobEffect radiation() {
        return IC2ContentRegistries.mobEffect("radiation").get();
    }

    private RadiationPlatform() {
    }
}
