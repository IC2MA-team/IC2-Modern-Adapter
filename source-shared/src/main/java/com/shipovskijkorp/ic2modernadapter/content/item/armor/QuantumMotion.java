package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.content.item.tool.WrenchAction;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.mixin.QuantumFlightConnectionAccessor;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.WeakHashMap;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** Server validates equipment and consumes EU; local prediction uses the same motion rules. */
public final class QuantumMotion {
    public static final int JUMP = 1, FORWARD = 2, BOOST = 4, SNEAK = 8, HOVER_TOGGLE = 16, HUD_TOGGLE = 32, LIFT_SLOW = 64;
    private static final int HELD = JUMP | FORWARD | BOOST | SNEAK | LIFT_SLOW;
    private static final WeakHashMap<Player, WearableControlSession> SERVER = new WeakHashMap<>();
    private static final WeakHashMap<Player, WearableControlSession> CLIENT = new WeakHashMap<>();
    private record WrenchInput(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dimension, long tick) {}
    private static final WeakHashMap<Player, WrenchInput> WRENCH_INPUT = new WeakHashMap<>();
    private QuantumMotion() {}

    public static boolean wrenchAltHeld(Player player) {
        var input = WRENCH_INPUT.get(player);
        if (input == null || !WrenchAction.held(player) || !input.dimension().equals(player.level().dimension())) return false;
        long age = player.level().getGameTime() - input.tick();
        return age >= 0 && age <= 8;
    }

    public static boolean wearsQuantum(Player player) {
        return SuitArmor.quantum(player.getItemBySlot(EquipmentSlot.HEAD))
                || SuitArmor.quantum(player.getItemBySlot(EquipmentSlot.CHEST))
                || SuitArmor.quantum(player.getItemBySlot(EquipmentSlot.LEGS))
                || SuitArmor.quantum(player.getItemBySlot(EquipmentSlot.FEET));
    }

    public static boolean hasFlight(ItemStack chest) {
        return SuitArmor.quantum(chest, EuElectricItemSpec.QUANTUM_CHESTPLATE) || JetpackFlight.type(chest) != null;
    }

    public static boolean usesControls(Player player) {
        return electricBoatDriver(player) || wearsQuantum(player) || hasFlight(player.getItemBySlot(EquipmentSlot.CHEST))
                || com.shipovskijkorp.ic2modernadapter.content.block.IronFenceBlock.nearPole(player)
                || com.shipovskijkorp.ic2modernadapter.content.block.ElasticSheetBlock.nearRubber(player);
    }

    private static boolean electricBoatDriver(Player player) {
        return player.getVehicle() instanceof com.shipovskijkorp.ic2modernadapter.boat.IndustrialBoat boat
                && boat.kind().lavaSafe() && boat.getControllingPassenger()==player;
    }
    public static boolean forwardHeld(Player player) {
        WearableControlSession state=SERVER.get(player);
        if(state==null)return false;
        return state.forwardHeld(player.level().getGameTime(), FORWARD);
    }

    public static boolean hover(ItemStack chest) {
        return hasFlight(chest)
                && IC2Stacks.electricData(chest).getBoolean("hoverMode");
    }

    public static int hudMode(ItemStack helmet) {
        return SuitArmor.quantum(helmet, EuElectricItemSpec.QUANTUM_HELMET)
                ? Math.floorMod(IC2Stacks.electricData(helmet).getInt("HudMode"), 4) : 0;
    }

    /** Payload contains only key flags, never a stack, player id, velocity or charge. */
    public static void receive(ServerPlayer player, int flags) {
        if ((flags & ~(HELD | HOVER_TOGGLE | HUD_TOGGLE)) != 0 || !player.isAlive()) return;
        // Wrench input does not make the player eligible for wearable motion.
        if ((flags & LIFT_SLOW) != 0 && !player.isSpectator() && WrenchAction.held(player)) {
            WRENCH_INPUT.put(player, new WrenchInput(player.level().dimension(), player.level().getGameTime()));
        } else {
            WRENCH_INPUT.remove(player);
        }
        if (!usesControls(player)) { SERVER.remove(player); return; }
        WearableControlSession state = SERVER.computeIfAbsent(player, p -> new WearableControlSession());
        state.recordInput(flags & HELD, player.level().getGameTime());
        if ((flags & HOVER_TOGGLE) != 0 && state.claimHoverToggle()) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (hasFlight(chest) && canMove(player)) setHover(player, chest, !hover(chest));
        }
        if ((flags & HUD_TOGGLE) != 0 && state.claimHudToggle()) {
            ItemStack head = player.getItemBySlot(EquipmentSlot.HEAD);
            if (SuitArmor.quantum(head, EuElectricItemSpec.QUANTUM_HELMET)) {
                int next = (hudMode(head) + 1) % 4;
                var tag = IC2Stacks.electricData(head);
                tag.putInt("HudMode", next); IC2Stacks.setElectricData(head, tag);
                player.getInventory().setChanged();
                player.displayClientMessage(Component.translatable("ic2ma.hud." + switch (next) {
                    case 1 -> "basic"; case 2 -> "extended"; case 3 -> "advanced"; default -> "disabled";
                }), true);
            }
        }
    }

    private static void setHover(ServerPlayer player, ItemStack chest, boolean active) {
        var tag = IC2Stacks.electricData(chest);
        tag.putBoolean("hoverMode", active); IC2Stacks.setElectricData(chest, tag);
        player.getInventory().setChanged();
        player.displayClientMessage(Component.translatable("message.ic2ma.quantum.hover_" + (active ? "on" : "off")), true);
    }

    public static void serverTick(ServerPlayer player) {
        if (electricBoatDriver(player)) return;
        if (!usesControls(player) || !canMove(player)) { SERVER.remove(player); return; }
        WearableControlSession state = SERVER.computeIfAbsent(player, p -> new WearableControlSession());
        long now = player.level().getGameTime();
        if (!state.current(now)) { state.jumpCharge = 0; return; }
        tick(player, state, state.input, true);
    }

    public static void clientTick(Player player, int flags) {
        if (!usesControls(player) || !canMove(player)) { CLIENT.remove(player); return; }
        WearableControlSession state = CLIENT.computeIfAbsent(player, p -> new WearableControlSession());
        state.input = flags & HELD;
        tick(player, state, state.input, false);
    }

    public static boolean jumpHeld(Player player) {
        WearableControlSession state = (player.level().isClientSide() ? CLIENT : SERVER).get(player);
        return state != null && (state.input & JUMP) != 0
                && (player.level().isClientSide() || player.level().getGameTime() - state.lastInput <= 8);
    }

    public static boolean slowLift(Player player) {
        WearableControlSession state = (player.level().isClientSide() ? CLIENT : SERVER).get(player);
        return state != null && (state.input & LIFT_SLOW) != 0
                && (player.level().isClientSide() || player.level().getGameTime() - state.lastInput <= 8);
    }

    public static boolean clientFlightActive(Player player) {
        WearableControlSession state = CLIENT.get(player);
        return state != null && state.flightActive;
    }

    private static boolean canMove(Player p) {
        return p.isAlive() && !p.isSpectator() && !p.getAbilities().flying && !p.isPassenger()
                && !p.isSleeping() && !p.isFallFlying();
    }

    private static void tick(Player p, WearableControlSession s, int input, boolean server) {
        s.flightActive = false;
        boolean jump = (input & JUMP) != 0, forward = (input & FORWARD) != 0;
        boolean boost = (input & BOOST) != 0, sneak = (input & SNEAK) != 0;
        ItemStack legs = p.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack boots = p.getItemBySlot(EquipmentSlot.FEET);
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);

        if (!QuantumLocomotion.stride(p, legs, jump, forward, boost, server)) return;
        QuantumLocomotion.jump(p, boots, s, jump, boost, server);

        if (JetpackFlight.type(chest) != null) {
            boolean hovering = hover(chest);
            s.flightActive = JetpackFlight.thrust(p, chest, hovering, jump, forward, sneak, server);
            if (server && hovering && p.onGround()) setHover((ServerPlayer) p, chest, false);
            return;
        }
        if (!SuitArmor.quantum(chest, EuElectricItemSpec.QUANTUM_CHESTPLATE)) return;
        boolean hover = hover(chest);
        if (hover && p.onGround() && !jump) {
            if (server) setHover((ServerPlayer) p, chest, false);
            return;
        }
        if (!jump && !hover) return;
        long charge = EuItemManager.stored(chest);
        if (charge <= 0) {
            if (server && hover) setHover((ServerPlayer) p, chest, false);
            return;
        }
        if (server && !p.onGround()) {
            long cost = QuantumMotionProfile.flightCost(charge, hover);
            if (!EuItemManager.use(chest, cost, null)) return;
            p.getInventory().setChanged();
        }
        float power = QuantumMotionProfile.power(charge);
        if (forward) p.moveRelative(.02F, new Vec3(0, 0, QuantumMotionProfile.forwardInput(power, hover)));
        power = QuantumMotionProfile.altitudePower(power, p.level().getMaxBuildHeight(), p.getY());
        Vec3 velocity = p.getDeltaMovement();
        p.setDeltaMovement(velocity.x, QuantumMotionProfile.vertical(power, velocity.y, hover, jump, sneak), velocity.z);
        s.flightActive = true;
        p.fallDistance = 0;
        // Clear only the vanilla floating counter while a charged and actively used jetpack exists.
        if (server && !p.onGround()) ((QuantumFlightConnectionAccessor) ((ServerPlayer) p).connection).ic2ma$setAboveGroundTickCount(0);
    }

}
