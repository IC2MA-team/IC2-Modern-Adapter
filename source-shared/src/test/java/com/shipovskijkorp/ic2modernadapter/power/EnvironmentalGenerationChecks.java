package com.shipovskijkorp.ic2modernadapter.power;

import java.util.ArrayList;
import java.util.Random;

/** Seeded comparison with the preceding IC2MA state transitions and formula evaluation order. */
public final class EnvironmentalGenerationChecks {
    private static void require(boolean condition, String label) {
        if (!condition) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        Random random = new Random(0x41860L);
        compareWater(random);
        compareActivity(random);
        compareWind(random);
        System.out.println("Environmental generation: 200000 water ticks, 100000 activity ticks, "
                + "10000 wind evolution steps and 20000 wind output cases passed.");
    }

    private static void compareWater(Random random) {
        // Independent expected state using the preceding IC2MA orchestration and WaterMillLogic.
        for (int scenario = 0; scenario < 100; scenario++) {
            var actual = new WaterMillFuelState();
            int ticks = 0, rate = 0, microStorage = 0;
            for (int i = 0; i < 2000; i++) {
                int waterBlocks = random.nextInt(27);
                int slot = random.nextInt(12); // 0: valid fuel, 1: non-fuel, otherwise empty
                int count = 1 + random.nextInt(5);
                boolean returns = random.nextBoolean();
                if (random.nextInt(150) == 0) {
                    int savedTicks = random.nextInt(2400) - 200;
                    int savedRate = random.nextInt(6) - 2;
                    actual.restoreFuel(savedTicks, savedRate);
                    ticks = Math.max(0, Math.min(WaterMillLogic.FUEL_CAPACITY, savedTicks));
                    rate = Math.max(1, Math.min(2, savedRate));
                    // The preceding implementation did not reset the transient passive accumulator on load.
                }
                boolean allowed = WaterMillLogic.canAcceptContainer(ticks);
                require(actual.canAcceptContainer() == allowed, "container capacity");
                if (allowed) {
                    if (slot == 0) {
                        boolean accept = WaterMillLogic.canConsumeContainer(ticks, count, returns);
                        require(actual.acceptContainer(count, returns) == accept, "container acceptance");
                        if (accept) {
                            ticks += WaterMillLogic.CONTAINER_FUEL;
                            rate = WaterMillLogic.containerOutputRate(returns);
                        }
                    } else if (slot != 1 && ticks <= 0) {
                        actual.accumulatePassive(waterBlocks);
                        var flow = WaterMillLogic.accumulate(waterBlocks, microStorage);
                        microStorage = flow.microStorage();
                        if (flow.energy() > 0) {
                            ticks++;
                            rate = flow.energy();
                        }
                    }
                }
                boolean converts = WaterMillLogic.canConvert(ticks);
                require(actual.hasFuel() == converts, "conversion callback condition");
                int expected = 0;
                if (converts) {
                    expected = rate;
                    ticks--;
                }
                require(actual.convertTick() == expected, "water output");
                require(actual.remainingTicks() == ticks && actual.outputRate() == rate, "water saved state");
                require(Float.floatToIntBits(WaterMillLogic.rotorSpeed(actual.remainingTicks(), waterBlocks))
                        == Float.floatToIntBits(WaterMillLogic.rotorSpeed(ticks, waterBlocks)), "rotor speed");
            }
        }
    }

    private static void compareActivity(Random random) {
        for (int scenario = 0; scenario < 100; scenario++) {
            var actual = new MillActivityWindow();
            int elapsed = -1, balance = 0, initial = random.nextInt(256);
            for (int i = 0; i < 1000; i++) {
                boolean producing = random.nextBoolean();
                var expected = new ArrayList<String>();
                if (elapsed < 0) {
                    expected.add("offset");
                    elapsed = initial;
                }
                if (elapsed % 256 == 0) {
                    expected.add("publish:" + (balance > 0));
                    balance = 0;
                }
                balance = producing ? balance + 1 : balance - 1;
                elapsed++;
                var trace = new ArrayList<String>();
                actual.tick(producing, () -> { trace.add("offset"); return initial; },
                        active -> trace.add("publish:" + active));
                require(trace.equals(expected), "activity callback order");
            }
        }
    }

    private static void compareWind(Random random) {
        for (int i = 0; i < 10000; i++) {
            int strength = random.nextInt(80) - 20;
            long seed = random.nextLong();
            var prior = new Random(seed);
            var next = new Random(seed);
            int expected = strength;
            int up = 10 - Math.max(0, strength - 20);
            int down = 10 - Math.max(0, 10 - strength);
            if (prior.nextInt(100) < up) expected++;
            else if (prior.nextInt(100) < down) expected--;
            int result = WindProfile.evolve(strength, bound -> {
                require(bound == 100, "random bound");
                return next.nextInt(bound);
            });
            require(expected == result && prior.nextLong() == next.nextLong(), "wind random stream");
        }
        for (int i = 0; i < 20000; i++) {
            int worldTop = random.nextInt(1024) - 16;
            int seaLevel = random.nextInt(1024) - 16;
            double y = random.nextDouble() * 1024 - 64;
            int strength = random.nextInt(60) - 10;
            boolean thunder = random.nextBoolean(), rain = random.nextBoolean();
            double height = Math.max(1, worldTop);
            double sea = Math.max(0, seaLevel);
            if (sea >= height) sea = height * .5;
            double peak = (height + sea) / 2.0;
            double t = y / peak, end = 1.125 * height / peak;
            double c = (end - 2) / ((end - 1) * (end - 1));
            double factor = Math.max(0, (2 + c) * t + (-1 - 2*c) * t*t + c*t*t*t);
            double expected = 2.4 * strength * factor * (thunder ? 1.5 : rain ? 1.25 : 1);
            var trace = new ArrayList<String>();
            double actual = WindProfile.output(strength, y, worldTop, seaLevel,
                    () -> { trace.add("thunder"); return thunder; },
                    () -> { trace.add("rain"); return rain; });
            require(Double.doubleToRawLongBits(expected) == Double.doubleToRawLongBits(actual), "wind output bits");
            require(trace.equals(thunder ? java.util.List.of("thunder") : java.util.List.of("thunder", "rain")), "weather read order");
        }
    }
}
