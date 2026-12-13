package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.radiation.RadiationProtection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/** Shared IC2 hazmat suit identity helpers. */
public final class HazmatSuit {
    private static final String NAMESPACE = "ic2ma";
    private static final Set<String> PIECES = Set.of(
            "hazmat_helmet",
            "hazmat_chestplate",
            "hazmat_leggings",
            "rubber_boots");
    private static final Map<EquipmentSlot, String> REQUIRED = Map.of(
            EquipmentSlot.HEAD, "hazmat_helmet",
            EquipmentSlot.CHEST, "hazmat_chestplate",
            EquipmentSlot.LEGS, "hazmat_leggings",
            EquipmentSlot.FEET, "rubber_boots");

    public static boolean isHazmatPiece(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && NAMESPACE.equals(id.getNamespace()) && PIECES.contains(id.getPath());
    }

    private static final Map<EquipmentSlot, String> QUANTUM = Map.of(
            EquipmentSlot.HEAD, "quantum_helmet", EquipmentSlot.CHEST, "quantum_chestplate",
            EquipmentSlot.LEGS, "quantum_leggings", EquipmentSlot.FEET, "quantum_boots");

    public static boolean protectsSlot(LivingEntity entity, EquipmentSlot slot) {
        ItemStack stack = entity.getItemBySlot(slot);
        if (stack.isEmpty()) return false;
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id != null && NAMESPACE.equals(id.getNamespace())) {
            if (id.getPath().equals(REQUIRED.get(slot))) return true;
            if (id.getPath().equals(QUANTUM.get(slot))) return EuItemManager.stored(stack) > 0;
        }
        return stack.getItem() instanceof RadiationProtection protection
                && protection.protectsFromRadiation(stack, entity, slot);
    }

    public static boolean hasCompleteSuit(LivingEntity entity) {
        Objects.requireNonNull(entity, "entity");
        return com.shipovskijkorp.ic2modernadapter.radiation.RadiationRules.completeProtection(
                protectsSlot(entity, EquipmentSlot.HEAD), protectsSlot(entity, EquipmentSlot.CHEST),
                protectsSlot(entity, EquipmentSlot.LEGS), protectsSlot(entity, EquipmentSlot.FEET));
    }

    public static int countPieces(LivingEntity entity) {
        int count = 0;
        for (EquipmentSlot slot : REQUIRED.keySet()) {
            if (isHazmatPiece(entity.getItemBySlot(slot))) {
                count++;
            }
        }
        return count;
    }

    private HazmatSuit() {
    }
}
