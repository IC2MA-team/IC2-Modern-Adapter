package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.energy.item.AttachedJetpackEnergy;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.mixin.QuantumFlightConnectionAccessor;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Shared motion and resource accounting for ordinary and attached jetpacks. */
public final class JetpackFlight {
    private JetpackFlight() {}
    public static JetpackRules.Type type(ItemStack chest) {
        if (JetpackFuel.isPack(chest)) return JetpackRules.Type.BIOGAS;
        if ((!chest.isEmpty() && chest.getItem() instanceof com.shipovskijkorp.ic2modernadapter.energy.item.SpecElectricItem electric
                && electric.spec() == EuElectricItemSpec.JETPACK_ELECTRIC) || AttachedJetpackEnergy.attached(chest))
            return JetpackRules.Type.ELECTRIC;
        return null;
    }
    public static long stored(ItemStack chest) { return JetpackFuel.isPack(chest) ? JetpackFuel.stored(chest) : EuItemManager.stored(chest); }
    public static long capacity(ItemStack chest) { return JetpackFuel.isPack(chest) ? JetpackFuel.CAPACITY : EuItemManager.capacity(chest); }
    public static boolean thrust(Player player, ItemStack chest, boolean hover, boolean jump, boolean forward, boolean sneak, boolean server) {
        JetpackRules.Type type = type(chest);
        if (type == null || (!jump && !hover)) return false;
        long stored = stored(chest);
        float power = JetpackRules.power(type, stored, capacity(chest));
        if (power <= 0) return false;
        if (server && !player.onGround()) {
            // Debit the last partial unit as well: a one-mB remainder must never provide infinite flight.
            long used = type == JetpackRules.Type.BIOGAS ? JetpackFuel.drain(chest, type.cost(hover), false)
                    : EuItemManager.discharge(chest, type.cost(hover), Integer.MAX_VALUE, true, false, false);
            if (used <= 0) return false;
            player.getInventory().setChanged();
        }
        if (forward) player.moveRelative(.02F, new Vec3(0, 0, JetpackRules.forwardInput(power, hover)));
        power = JetpackRules.altitudePower(type, power, player.getY(), player.level().getMaxBuildHeight());
        Vec3 velocity = player.getDeltaMovement();
        player.setDeltaMovement(velocity.x, JetpackRules.vertical(type, power, velocity.y, hover, jump, sneak), velocity.z);
        player.fallDistance = 0;
        if (server && !player.onGround()) ((QuantumFlightConnectionAccessor)((ServerPlayer)player).connection).ic2ma$setAboveGroundTickCount(0);
        return true;
    }
}
