package com.shipovskijkorp.ic2modernadapter.content.item.armor;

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
    private static final WeakHashMap<Player, State> SERVER = new WeakHashMap<>();
    private static final WeakHashMap<Player, State> CLIENT = new WeakHashMap<>();
    private QuantumMotion() {}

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
        return wearsQuantum(player) || hasFlight(player.getItemBySlot(EquipmentSlot.CHEST))
                || com.shipovskijkorp.ic2modernadapter.content.block.IronFenceBlock.nearPole(player)
                || com.shipovskijkorp.ic2modernadapter.content.block.ElasticSheetBlock.nearRubber(player);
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
        if (!usesControls(player)) { SERVER.remove(player); return; }
        State state = SERVER.computeIfAbsent(player, p -> new State());
        state.input = flags & HELD;
        state.lastInput = player.level().getGameTime();
        if ((flags & HOVER_TOGGLE) != 0 && state.lastInput >= state.nextHover) {
            state.nextHover = state.lastInput + 10;
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (hasFlight(chest) && canMove(player)) setHover(player, chest, !hover(chest));
        }
        if ((flags & HUD_TOGGLE) != 0 && state.lastInput >= state.nextHud) {
            state.nextHud = state.lastInput + 10;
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
        if (!usesControls(player) || !canMove(player)) { SERVER.remove(player); return; }
        State state = SERVER.computeIfAbsent(player, p -> new State());
        long now = player.level().getGameTime();
        if (now < state.lastInput || now - state.lastInput > 8) { state.jumpCharge = 0; return; }
        tick(player, state, state.input, true);
    }

    public static void clientTick(Player player, int flags) {
        if (!usesControls(player) || !canMove(player)) { CLIENT.remove(player); return; }
        State state = CLIENT.computeIfAbsent(player, p -> new State());
        state.input = flags & HELD;
        tick(player, state, state.input, false);
    }

    public static boolean jumpHeld(Player player) {
        State state = (player.level().isClientSide() ? CLIENT : SERVER).get(player);
        return state != null && (state.input & JUMP) != 0
                && (player.level().isClientSide() || player.level().getGameTime() - state.lastInput <= 8);
    }

    public static boolean slowLift(Player player) {
        State state = (player.level().isClientSide() ? CLIENT : SERVER).get(player);
        return state != null && (state.input & LIFT_SLOW) != 0
                && (player.level().isClientSide() || player.level().getGameTime() - state.lastInput <= 8);
    }

    public static boolean clientFlightActive(Player player) {
        State state = CLIENT.get(player);
        return state != null && state.flightActive;
    }

    private static boolean canMove(Player p) {
        return p.isAlive() && !p.isSpectator() && !p.getAbilities().flying && !p.isPassenger()
                && !p.isSleeping() && !p.isFallFlying();
    }

    private static void tick(Player p, State s, int input, boolean server) {
        s.flightActive = false;
        boolean jump = (input & JUMP) != 0, forward = (input & FORWARD) != 0;
        boolean boost = (input & BOOST) != 0, sneak = (input & SNEAK) != 0;
        ItemStack legs = p.getItemBySlot(EquipmentSlot.LEGS);
        ItemStack boots = p.getItemBySlot(EquipmentSlot.FEET);
        ItemStack chest = p.getItemBySlot(EquipmentSlot.CHEST);

        // The original leggings accumulate ten active ticks before each 1,000 EU debit.
        if (SuitArmor.quantum(legs, EuElectricItemSpec.QUANTUM_LEGGINGS)) {
            if (EuItemManager.canUse(legs, 1000) && (p.onGround() || p.isInWater()) && forward && p.isSprinting()) {
                if (server) {
                    var tag = IC2Stacks.electricData(legs);
                    int ticks = Math.floorMod(tag.getInt("speedTicker"), 10) + 1;
                    if (ticks >= 10) {
                        if (!EuItemManager.use(legs, 1000, null)) return;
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
                    s.jumpCharge *= .75F;
                    if (s.jumpCharge < .005F) s.jumpCharge = 0;
                }
            }
        }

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
            long cost = Math.min(charge, hover ? 7L : 8L);
            if (!EuItemManager.use(chest, cost, null)) return;
            p.getInventory().setChanged();
        }
        float power = Math.min(1F, charge / 500_000F);
        if (forward) p.moveRelative(.02F, new Vec3(0, 0, .4F * power * (hover ? 2F : .3F)));
        double ceiling = p.level().getMaxBuildHeight() / .9;
        if (p.getY() > ceiling - 25) power *= (float) Math.max(0, (ceiling - p.getY()) / 25);
        Vec3 velocity = p.getDeltaMovement();
        double vertical = Math.min(velocity.y + power * .2F, .6F);
        if (hover) {
            double target = (jump ? .1 : 0) - (sneak ? .1 : 0);
            if (vertical > target) vertical = Math.max(target, velocity.y);
        }
        p.setDeltaMovement(velocity.x, vertical, velocity.z);
        s.flightActive = true;
        p.fallDistance = 0;
        // Clear only the vanilla floating counter while a charged and actively used jetpack exists.
        if (server && !p.onGround()) ((QuantumFlightConnectionAccessor) ((ServerPlayer) p).connection).ic2ma$setAboveGroundTickCount(0);
    }

    private static final class State {
        int input;
        long lastInput = Long.MIN_VALUE / 2, nextHover, nextHud;
        float jumpCharge;
        boolean flightActive;
    }
}
