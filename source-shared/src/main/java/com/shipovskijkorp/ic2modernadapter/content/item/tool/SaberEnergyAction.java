package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.energy.item.SpecElectricItem;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Energy accounting for active saber actions. The item owns side/creative checks. */
final class SaberEnergyAction {
    private SaberEnergyAction() {}
    static boolean spend(ItemStack stack, long amount, LivingEntity user) {
        if (EuItemManager.use(stack, amount, user)) return true;
        ToolData.flag(stack, "active", false);
        return false;
    }
    static void strike(ItemStack stack, LivingEntity target, LivingEntity attacker, ElectricMiningToolItem tool) {
        if (spend(stack, 400, attacker)) {
            for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
                if (!EuItemManager.canUse(stack, 2000)) break;
                ItemStack armor = target.getItemBySlot(slot);
                var electric = EuItemManager.electric(armor);
                if (!(electric instanceof SpecElectricItem spec)) continue;
                String path = spec.spec().itemPath();
                if (!path.startsWith("nano_") && !path.startsWith("quantum_")) continue;
                long amount = path.startsWith("nano_") ? 48_000 : 300_000;
                // Limit discharge to the saber's tier. Do not delete a higher-tier item.
                long drained = EuItemManager.discharge(armor, amount, tool.spec().tier(), true, false, false);
                if (drained > 0) spend(stack, 2000, attacker);
            }
        }
    }
}
