package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Applies the leg and boot abilities before chest flight; false from stride aborts this tick. */
final class QuantumLocomotion {
    private QuantumLocomotion() {}

    static boolean stride(Player p, ItemStack legs, boolean jump, boolean forward, boolean boost, boolean server) {
        // The leggings accumulate ten active ticks before each 1,000 EU debit.
        if (SuitArmor.quantum(legs, EuElectricItemSpec.QUANTUM_LEGGINGS)) {
            if (EuItemManager.canUse(legs, 1000) && (p.onGround() || p.isInWater()) && forward && (com.shipovskijkorp.ic2modernadapter.config.GeneralConfig.bool("misc/quantumSpeedOnSprint",true) ? p.isSprinting() : boost)) {
                if (server) {
                    var tag = IC2Stacks.electricData(legs);
                    int ticks = QuantumMotionProfile.nextStrideTick(tag.getInt("speedTicker"));
                    if (ticks >= 10) {
                        if (!EuItemManager.use(legs, 1000, null)) return false;
                        ticks = 0;
                        p.getInventory().setChanged();
                    }
                    // Read fresh data after the EU debit; never restore a stale charge tag.
                    tag = IC2Stacks.electricData(legs);
                    tag.putInt("speedTicker", ticks); IC2Stacks.setElectricData(legs, tag);
                }
                if (p.isInWater() && jump) p.setDeltaMovement(p.getDeltaMovement().add(0, .1, 0));
                p.moveRelative(p.isInWater() ? .1F : .22F, new Vec3(0, 0, 1));
            }
        }
        return true;
    }

    static void jump(Player p, ItemStack boots, WearableControlSession s, boolean jump, boolean boost, boolean server) {
        if (!SuitArmor.quantum(boots, EuElectricItemSpec.QUANTUM_BOOTS)) {
            s.jumpCharge = 0;
        } else if (p.onGround()) {
            s.jumpCharge = EuItemManager.canUse(boots, 4000) ? 1F : 0F;
        } else if (s.jumpCharge > 0) {
            Vec3 velocity = p.getDeltaMovement();
            if (!jump || !boost || p.isInWater() || (!server && velocity.y < 0)) {
                s.jumpCharge = 0;
            } else {
                if (s.jumpCharge == 1F) {
                    if (server && !EuItemManager.use(boots, 4000, null)) s.jumpCharge = 0;
                    else if (!server && !EuItemManager.canUse(boots, 4000)) s.jumpCharge = 0;
                    if (s.jumpCharge > 0) {
                        p.setDeltaMovement(velocity.x * 3.5, velocity.y, velocity.z * 3.5);
                        if (server) p.getInventory().setChanged();
                    }
                }
                if (s.jumpCharge > 0) {
                    p.setDeltaMovement(p.getDeltaMovement().add(0, s.jumpCharge * .3F, 0));
                    s.jumpCharge = QuantumMotionProfile.decayJump(s.jumpCharge);
                }
            }
        }
    }
}
