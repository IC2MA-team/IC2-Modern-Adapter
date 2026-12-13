package com.shipovskijkorp.ic2modernadapter.reactor;

import java.util.Random;

public final class ReactorPulseBudgetChecks {
    private static void require(boolean ok, String label) { if (!ok) throw new AssertionError(label); }

    public static void main(String[] args) {
        Random random = new Random(0x52454143L);
        ReactorPulseBudget budget = new ReactorPulseBudget();
        double fraction = 0;
        for (int i = 0; i < 5000; i++) {
            if (random.nextInt(13) == 0) { budget.reset(); fraction = 0; }
            float output = random.nextFloat() * 12000;
            double generated = output + fraction;
            long integer = (long) Math.floor(generated);
            fraction = generated - integer;
            long offered = Math.min(integer, 8192L);
            budget.begin(output, 8192L);
            require(budget.offered() == offered, "offer " + i);
            for (int side = 0; side < 6; side++) {
                int amount = random.nextInt(5000) - 100;
                boolean simulate = random.nextBoolean();
                long drawn = Math.min(Math.max(0, amount), offered);
                require(budget.draw(amount, simulate) == drawn, "draw " + i);
                if (!simulate) offered -= drawn;
                require(budget.offered() == offered, "remaining " + i);
            }
            budget.finish();
            require(budget.offered() == 0, "unused energy discarded");
        }
        System.out.println("Reactor pulse budget checks passed: 5,000 ticks (six draw attempts each)");
    }
}
