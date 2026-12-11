package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.radiation.RadiationDamage;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Special armor priorities, independently of vanilla armor points. All damage is in health points. */
public final class SuitArmorProtection {
    public static final long QUANTUM_COST = 20_000L;
    private static final EquipmentSlot[] SLOTS = { EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET };
    private static final double[] QUANTUM_RATIOS = {.15, .48, .30, .15};
    private SuitArmorProtection() {}

    public static boolean environmental(DamageSource source) {
        return source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.ON_FIRE)
                || source.is(DamageTypes.LAVA) || source.is(DamageTypes.HOT_FLOOR)
                || source.is(DamageTypes.IN_WALL) || source.is(RadiationDamage.KEY)
                || source.is(DamageTypes.LIGHTNING_BOLT)
                || source.is(com.shipovskijkorp.ic2modernadapter.tesla.AbstractTeslaBlockEntity.ELECTRICITY);
    }

    public static float reduce(LivingEntity entity, DamageSource source, float damage) {
        if (entity.level().isClientSide() || !Float.isFinite(damage) || damage <= 0
                || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return damage;
        if (environmental(source) && HazmatSuit.isHazmatPiece(entity.getItemBySlot(EquipmentSlot.HEAD))
                && HazmatSuit.hasCompleteSuit(entity)) {
            if (source.is(DamageTypes.IN_FIRE) || source.is(DamageTypes.LAVA) || source.is(DamageTypes.HOT_FLOOR))
                entity.addEffect(new MobEffectInstance(MobEffects.FIRE_RESISTANCE, 60, 1));
            return 0;
        }
        boolean fall = source.is(DamageTypeTags.IS_FALL);
        List<Piece> pieces = new ArrayList<>(4);
        for (int i = 0; i < SLOTS.length; i++) {
            EquipmentSlot slot = SLOTS[i];
            ItemStack stack = entity.getItemBySlot(slot);
            if (SuitArmor.quantum(stack)) {
                int priority = fall && slot == EquipmentSlot.FEET ? 10 : fall && slot == EquipmentSlot.LEGS ? 9 : 8;
                double ratio = priority == 10 ? 1 : priority == 9 ? .8 : QUANTUM_RATIOS[i];
                // The old special armor API expressed the energy-dependent ceiling in 1/25 HP.
                double capacity = Math.floor(25.0 * EuItemManager.stored(stack) / QUANTUM_COST) / 25.0;
                pieces.add(new Piece(slot, stack, priority, ratio, capacity, true));
            } else if (HazmatSuit.isHazmatPiece(stack)) {
                boolean boots = fall && slot == EquipmentSlot.FEET;
                int life = Math.max(0, stack.getMaxDamage() - stack.getDamageValue());
                pieces.add(new Piece(slot, stack, boots ? 10 : 0, boots ? (damage < 8 ? 1 : .875) : .05,
                        boots ? (life + 2) * 2.0 : (life + 2) / 2, false));
            }
        }
        double remaining = damage;
        for (int priority : new int[]{10, 9, 8, 0}) {
            if (remaining <= 0) break;
            List<Piece> group = new ArrayList<>(4);
            for (Piece piece : pieces) if (piece.priority == priority && piece.capacity > 0) group.add(piece);
            if (group.isEmpty()) continue;
            double ratio = group.stream().mapToDouble(Piece::ratio).sum();
            double requested = Math.min(1, ratio) * remaining;
            double available = requested, weights = ratio;
            // Redistribute only within a group whose total nominal protection reaches 100%.
            if (ratio >= 1) {
                boolean changed;
                do {
                    changed = false;
                    for (int i = group.size() - 1; i >= 0; i--) {
                        Piece p = group.get(i);
                        if (weights > 0 && p.capacity < available * p.ratio / weights) {
                            pay(entity, p, p.capacity, fall);
                            available -= p.capacity;
                            weights -= p.ratio;
                            remaining -= p.capacity;
                            group.remove(i);
                            changed = true;
                        }
                    }
                } while (changed && weights > 0);
            }
            for (Piece p : group) {
                if (weights <= 0) break;
                double absorbed = Math.min(p.capacity, available * p.ratio / weights);
                pay(entity, p, absorbed, fall);
                remaining -= absorbed;
            }
        }
        // NanoSuit keeps its existing behavior, but cannot draw EU for damage already stopped by quantum armor.
        if (remaining > 0) remaining = NanoArmorProtection.reduce(entity, source, (float) remaining);
        return (float) Math.max(0, remaining);
    }

    private static void pay(LivingEntity entity, Piece piece, double absorbed, boolean fall) {
        if (absorbed <= 0) return;
        int damage = Math.max(1, (int) absorbed);
        if (piece.quantum) {
            EuItemManager.discharge(piece.stack, QUANTUM_COST * damage, Integer.MAX_VALUE, true, false, false);
        } else {
            ArmorVersionSupport.wear(piece.stack, entity, piece.slot,
                    fall && piece.slot == EquipmentSlot.FEET ? (damage + 1) / 2 : damage * 2);
        }
        if (entity instanceof Player player) player.getInventory().setChanged();
    }

    public static boolean absorbFall(LivingEntity entity, float distance, float multiplier) {
        if (entity.level().isClientSide() || !Float.isFinite(distance) || !Float.isFinite(multiplier) || multiplier <= 0
                || entity instanceof Player p && p.getAbilities().invulnerable) return false;
        ItemStack boots = entity.getItemBySlot(EquipmentSlot.FEET);
        if (SuitArmor.quantum(boots, EuElectricItemSpec.QUANTUM_BOOTS)) {
            long cost = QUANTUM_COST * Math.max(0L, (long) distance - 10L);
            if (EuItemManager.canUse(boots, cost) && EuItemManager.use(boots, cost, null)) {
                if (entity instanceof Player p) p.getInventory().setChanged();
                return true;
            }
        } else if (entity instanceof Player p && HazmatSuit.isHazmatPiece(boots)) {
            int damage = (int) distance - 3;
            int wear = (damage + 1) / 2;
            if (damage >= 0 && damage < 8 && wear <= boots.getMaxDamage() - boots.getDamageValue()) {
                ArmorVersionSupport.wear(boots, p, EquipmentSlot.FEET, wear);
                p.getInventory().setChanged();
                return true;
            }
        }
        return NanoArmorProtection.absorbSmallFall(entity, distance, multiplier);
    }

    private record Piece(EquipmentSlot slot, ItemStack stack, int priority, double ratio, double capacity, boolean quantum) {}
}
