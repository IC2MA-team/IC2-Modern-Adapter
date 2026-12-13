package com.shipovskijkorp.ic2modernadapter.power;

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TeleporterEnergyTest {
    @Test void insufficientPowerDoesNotProducePartialWithdrawal() {
        assertNull(UtilityRules.teleportWithdrawals(40_001, 40_000));
        assertNull(UtilityRules.teleportWithdrawals(1));
        assertNull(UtilityRules.teleportWithdrawals(0, 40_000));
        assertArrayEquals(new long[]{10_000, 30_000}, UtilityRules.teleportWithdrawals(40_000, 10_000, 40_000));
    }

    @Test void splitsTheActualCostAcrossStorageBlocks() {
        assertArrayEquals(new long[]{20_000, 20_000}, UtilityRules.teleportWithdrawals(40_000, 40_000, 40_000));
        assertArrayEquals(new long[]{0, 11, 10}, UtilityRules.teleportWithdrawals(21, 0, 30, 30));
        assertArrayEquals(new long[]{1, 0, 0}, UtilityRules.teleportWithdrawals(1, 5, 5, 5));
        assertArrayEquals(new long[]{0, 1}, UtilityRules.teleportWithdrawals(1, Long.MIN_VALUE, Long.MAX_VALUE));
    }

    @Test void choosesSafeLandingWithoutRequiringExtraHeadroom() {
        assertEquals(65.5, UtilityRules.teleportLandingY(64, y -> true));
        assertEquals(65.0, UtilityRules.teleportLandingY(64, y -> y + 1.8 <= 67));
        assertTrue(Double.isNaN(UtilityRules.teleportLandingY(64, y -> false)));
    }

    @Test void fullCostAndSourceBoundsHoldForRandomAdjacentStorages() {
        Random random = new Random(222);
        for (int trial = 0; trial < 2000; trial++) {
            long[] balances = new long[random.nextInt(7)];
            for (int i = 0; i < balances.length; i++) balances[i] = random.nextInt(40_000_001);
            long total = Arrays.stream(balances).sum();
            long cost = 1 + random.nextLong(240_000_000L);
            long[] plan = UtilityRules.teleportWithdrawals(cost, balances);
            if (cost > total) { assertNull(plan); continue; }
            assertNotNull(plan);
            assertEquals(cost, Arrays.stream(plan).sum());
            for (int i = 0; i < plan.length; i++) assertTrue(plan[i] >= 0 && plan[i] <= balances[i]);
        }
    }
}
