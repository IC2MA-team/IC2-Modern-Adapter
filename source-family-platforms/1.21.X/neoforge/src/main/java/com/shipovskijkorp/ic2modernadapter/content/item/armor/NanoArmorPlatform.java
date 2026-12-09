package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.ArmorHurtEvent;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.bus.api.EventPriority;

public final class NanoArmorPlatform {
    private NanoArmorPlatform() {}
    public static void register() {
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, NanoArmorPlatform::fall);
        NeoForge.EVENT_BUS.addListener(EventPriority.LOWEST, NanoArmorPlatform::armorWear);
    }
    private static void fall(LivingFallEvent event) {
        if (SuitArmorProtection.absorbFall(event.getEntity(), event.getDistance(), event.getDamageMultiplier())) event.setCanceled(true);
    }
    private static void armorWear(ArmorHurtEvent event) {
        for (var slot : event.getArmorMap().keySet()) {
            if (HazmatSuit.isHazmatPiece(event.getEntity().getItemBySlot(slot))) event.setNewDamage(slot, 0);
        }
    }
}
