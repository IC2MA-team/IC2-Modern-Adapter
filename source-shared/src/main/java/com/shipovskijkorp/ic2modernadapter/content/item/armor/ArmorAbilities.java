package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.radiation.RadiationPlatform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class ArmorAbilities {
    private ArmorAbilities() {}

    public static void tickHazmat(ItemStack stack, ServerPlayer player) {
        if (!player.isAlive() || player.getItemBySlot(EquipmentSlot.HEAD) != stack) return;
        if (player.isOnFire() && HazmatSuit.hasCompleteSuit(player)) {
            if (player.isInLava()) player.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 20, 0, true, true));
            player.clearFire();
        }
        int air = player.getAirSupply();
        if (air <= 100) {
            int needed = Math.max(0, (300 - air) * 1000 / 150);
            int supplied = ArmorConsumables.supplyAir(player, needed);
            if (supplied > 0) player.setAirSupply(Math.min(player.getMaxAirSupply(), air + supplied * 150 / 1000));
        }
    }

    public static void tickQuantum(ItemStack stack, ServerPlayer player, EuElectricItemSpec spec) {
        if (!player.isAlive()) return;
        if (spec == EuElectricItemSpec.QUANTUM_CHESTPLATE && player.getItemBySlot(EquipmentSlot.CHEST) == stack) {
            // In IC2 this extinguishes the wearer even with a discharged chestplate.
            if (player.isOnFire()) player.clearFire();
            return;
        }
        if (spec != EuElectricItemSpec.QUANTUM_HELMET || player.getItemBySlot(EquipmentSlot.HEAD) != stack) return;
        int air = player.getAirSupply();
        if (air < 100 && EuItemManager.use(stack, 1000, null)) {
            player.setAirSupply(Math.min(player.getMaxAirSupply(), air + 200));
            player.getInventory().setChanged();
        }
        if (player.getFoodData().needsFood() && EuItemManager.canUse(stack, 1000) && ArmorConsumables.autoFeed(player)) {
            EuItemManager.use(stack, 1000, null);
            player.getInventory().setChanged();
        }
        long beforeTreatment = EuItemManager.stored(stack);
        ArmorVersionSupport.treatEffects(player, stack);
        RadiationPlatform.treatWithQuantumHelmet(player, stack);
        if (EuItemManager.stored(stack) != beforeTreatment) player.getInventory().setChanged();
    }
}
