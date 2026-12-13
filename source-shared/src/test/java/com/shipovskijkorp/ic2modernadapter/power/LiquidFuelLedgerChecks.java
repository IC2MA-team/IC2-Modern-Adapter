package com.shipovskijkorp.ic2modernadapter.power;

import java.util.Random;

public final class LiquidFuelLedgerChecks {
    private static void require(boolean ok, String label) { if (!ok) throw new AssertionError(label); }

    public static void main(String[] args) {
        Random random = new Random(0x464C5549L);
        LiquidFuelLedger ledger = new LiquidFuelLedger();
        int pending = 0, rate = 32;
        int[][] fuels = {{32,16},{3,8},{8,8},{16,8},{128,32}};
        for (int i = 0; i < 5000; i++) {
            if (i % 23 == 0) {
                int raw = random.nextInt(400) - 50, rawRate = random.nextInt(5) == 0 ? -1 : new int[]{8,16,32}[random.nextInt(3)];
                ledger.restore(raw, rawRate);
                pending = Math.max(0, Math.min(256, raw)); rate = rawRate == 8 || rawRate == 16 || rawRate == 32 ? rawRate : 32;
            }
            int[] type = fuels[random.nextInt(fuels.length)];
            int available = random.nextInt(6), room = random.nextInt(50);
            boolean hasFuel = random.nextBoolean();
            int planned = hasFuel ? ledger.planRefill(available, type[0], type[1], room) : 0;
            int consumed = 0;
            if (pending < rate && hasFuel && available > 0 && (pending == 0 || rate == type[1]) && room >= type[1]) {
                consumed = Math.min(Math.max(1, (type[1] + type[0] - 1) / type[0]), available);
                pending += consumed * type[0]; rate = type[1];
            }
            require(planned == consumed, "refill " + i);
            if (planned > 0) ledger.recordFuel(planned, type[0], type[1]);
            int produced = pending <= 0 || room < rate ? 0 : Math.min(rate, pending);
            pending -= produced;
            require(ledger.produce(room) == produced && ledger.pending() == pending && ledger.rate() == rate, "production " + i);
        }
        System.out.println("Liquid fuel ledger checks passed: 5,000 cycles");
    }
}
