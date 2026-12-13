package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Regression oracle derived from the preceding IC2MA implementation, not from the original IC2 binary. */
public final class EquipmentArchitectureChecks {
    private static void same(boolean condition, String detail) {
        if (!condition) throw new AssertionError(detail);
    }
    private static void bits(double expected, double actual, String detail) {
        same(Double.doubleToLongBits(expected) == Double.doubleToLongBits(actual), detail + ": " + expected + " != " + actual);
    }
    private static void bits(float expected, float actual, String detail) {
        same(Float.floatToIntBits(expected) == Float.floatToIntBits(actual), detail + ": " + expected + " != " + actual);
    }
    private record Payment(int slot, double absorbed) {}
    private record Result(double remaining, List<Payment> payments) {}

    private static Result priorAllocation(double damage, List<ProtectionAllocator.Layer<Integer>> pieces) {
        double remaining = damage;
        List<Payment> payments = new ArrayList<>();
        for (int priority : new int[]{10, 9, 8, 0}) {
            if (remaining <= 0) break;
            var group = new ArrayList<ProtectionAllocator.Layer<Integer>>(4);
            for (var piece : pieces) if (piece.priority() == priority && piece.capacity() > 0) group.add(piece);
            if (group.isEmpty()) continue;
            double ratio = group.stream().mapToDouble(ProtectionAllocator.Layer::ratio).sum();
            double requested = Math.min(1, ratio) * remaining;
            double available = requested, weights = ratio;
            if (ratio >= 1) {
                boolean changed;
                do {
                    changed = false;
                    for (int i = group.size() - 1; i >= 0; i--) {
                        var p = group.get(i);
                        if (weights > 0 && p.capacity() < available * p.ratio() / weights) {
                            payments.add(new Payment(p.target(), p.capacity()));
                            available -= p.capacity();
                            weights -= p.ratio();
                            remaining -= p.capacity();
                            group.remove(i);
                            changed = true;
                        }
                    }
                } while (changed && weights > 0);
            }
            for (var p : group) {
                if (weights <= 0) break;
                double absorbed = Math.min(p.capacity(), available * p.ratio() / weights);
                payments.add(new Payment(p.target(), absorbed));
                remaining -= absorbed;
            }
        }
        return new Result(remaining, payments);
    }

    private static void allocation() {
        var random = new Random(0x71A4B5L);
        double[] quantum = {.15, .48, .30, .15};
        for (int scenario = 0; scenario < 12_000; scenario++) {
            float damage = scenario < 4 ? scenario : random.nextFloat() * 200F;
            boolean fall = random.nextBoolean();
            List<ProtectionAllocator.Layer<Integer>> pieces = new ArrayList<>();
            for (int slot = 0; slot < 4; slot++) {
                int kind = random.nextInt(3);
                if (kind == 0) continue;
                int priority = kind == 1 ? (fall && slot == 3 ? 10 : fall && slot == 2 ? 9 : 8) : (fall && slot == 3 ? 10 : 0);
                double ratio = kind == 1 ? (priority == 10 ? 1 : priority == 9 ? .8 : quantum[slot]) : (priority == 10 ? (damage < 8 ? 1 : .875) : .05);
                long stored = scenario % 7 == 0 ? 0 : random.nextInt(2_000_000);
                int life = random.nextInt(100);
                double capacity = kind == 1 ? Math.floor(25.0 * stored / 20_000L) / 25.0 : (priority == 10 ? (life + 2) * 2.0 : (life + 2) / 2);
                pieces.add(new ProtectionAllocator.Layer<>(slot, priority, ratio, capacity));
            }
            var expected = priorAllocation(damage, pieces);
            List<Payment> actual = new ArrayList<>();
            double remaining = ProtectionAllocator.allocate(damage, pieces, (layer, value) -> actual.add(new Payment(layer.target(), value)));
            bits(expected.remaining(), remaining, "remaining damage " + scenario);
            same(expected.payments().equals(actual), "payment order/amount " + scenario);
        }
        // Explicit full nominal coverage with a depleted layer requiring redistribution.
        var layers = List.of(new ProtectionAllocator.Layer<>(0, 8, .5, 1), new ProtectionAllocator.Layer<>(1, 8, .5, 50));
        List<Payment> payments = new ArrayList<>();
        bits(0.0, ProtectionAllocator.allocate(10, layers, (layer, n) -> payments.add(new Payment(layer.target(), n))), "redistribution remainder");
        same(payments.equals(List.of(new Payment(0, 1), new Payment(1, 9))), "redistribution order");
        System.out.println("Protection allocation: 12000 seeded scenarios plus explicit redistribution, ordered payments identical.");
    }

    private static void motion() {
        Random r = new Random(0x351AB7L);
        for (int i = 0; i < 10_000; i++) {
            long stored = i < 10 ? i : r.nextInt(2_000_000);
            int height = switch (i % 3) { case 0 -> 256; case 1 -> 320; default -> 384; };
            double y = r.nextDouble() * 512 - 64, previous = r.nextDouble() * 4 - 2;
            boolean hover = r.nextBoolean(), jump = r.nextBoolean(), sneak = r.nextBoolean();
            int oldTicker = r.nextInt();
            same(QuantumMotionProfile.nextStrideTick(oldTicker) == Math.floorMod(oldTicker, 10) + 1, "stride counter");
            float charge = r.nextFloat();
            float expectedCharge = charge;
            expectedCharge *= .75F;
            if (expectedCharge < .005F) expectedCharge = 0;
            bits(expectedCharge, QuantumMotionProfile.decayJump(charge), "boot boost");
            same(QuantumMotionProfile.flightCost(stored, hover) == Math.min(stored, hover ? 7L : 8L), "flight cost");
            float power = Math.min(1F, stored / 500_000F);
            bits(power, QuantumMotionProfile.power(stored), "power");
            bits(.4F * power * (hover ? 2F : .3F), QuantumMotionProfile.forwardInput(power, hover), "forward");
            double ceiling = height / .9;
            if (y > ceiling - 25) power *= (float) Math.max(0, (ceiling - y) / 25);
            bits(power, QuantumMotionProfile.altitudePower(QuantumMotionProfile.power(stored), height, y), "altitude");
            double vertical = Math.min(previous + power * .2F, .6F);
            if (hover) {
                double target = (jump ? .1 : 0) - (sneak ? .1 : 0);
                if (vertical > target) vertical = Math.max(target, previous);
            }
            bits(vertical, QuantumMotionProfile.vertical(power, previous, hover, jump, sneak), "vertical");
        }
        bits(0F, QuantumMotionProfile.decayJump(.005F), "small boost ends");
        System.out.println("Quantum motion: 10000 seeded scenarios, float/double bit parity.");
    }

    private static void controls() {
        var state = new WearableControlSession();
        long oldLast = Long.MIN_VALUE / 2, oldHover = 0, oldHud = 0;
        int oldInput = 0;
        var r = new Random(0x771A4L);
        long tick = 0;
        for (int i = 0; i < 20_000; i++) {
            tick += r.nextInt(16) - 4;
            if (r.nextBoolean()) {
                oldInput = r.nextInt(128);
                oldLast = tick;
                state.recordInput(oldInput, oldLast);
                if (r.nextBoolean()) {
                    boolean allowed = oldLast >= oldHover;
                    if (allowed) oldHover = oldLast + 10;
                    same(allowed == state.claimHoverToggle(), "hover cooldown");
                }
                if (r.nextBoolean()) {
                    boolean allowed = oldLast >= oldHud;
                    if (allowed) oldHud = oldLast + 10;
                    same(allowed == state.claimHudToggle(), "HUD cooldown");
                }
            }
            same(state.current(tick) == !(tick < oldLast || tick - oldLast > 8), "input expiration");
            long age = tick - oldLast;
            same(state.forwardHeld(tick, 2) == (age >= 0 && age <= 8 && (oldInput & 2) != 0), "forward");
            same(state.input == oldInput && state.lastInput == oldLast && state.nextHover == oldHover && state.nextHud == oldHud, "session state");
        }
        System.out.println("Wearable control session: 20000 seeded events, expiry and cooldown parity.");
    }

    public static void main(String[] args) { allocation(); motion(); controls(); }
}
