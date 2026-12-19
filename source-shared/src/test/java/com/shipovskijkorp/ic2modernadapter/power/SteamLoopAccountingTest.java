package com.shipovskijkorp.ic2modernadapter.power;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class SteamLoopAccountingTest {
    @Test
    void bothTurbineStagesAndTheCondenserReturnTheBoilerWater() {
        int originalWater = 1000;
        int boilerSteam = originalWater * SteamLoopAccounting.STEAM_PER_WATER;
        int firstStageCondensate = SteamLoopAccounting.turbineCondensation(boilerSteam, true);
        assertEquals(0, firstStageCondensate);
        int secondStageSteam = boilerSteam - firstStageCondensate;
        int secondStageCondensate = SteamLoopAccounting.turbineCondensation(secondStageSteam, false);
        int condenserSteam = secondStageSteam - secondStageCondensate;
        assertEquals(90_000, condenserSteam);
        int recovered = secondStageCondensate / SteamLoopAccounting.STEAM_PER_WATER
                + condenserSteam / SteamLoopAccounting.CONDENSER_BATCH_STEAM * SteamLoopAccounting.CONDENSER_BATCH_WATER;
        assertEquals(originalWater, recovered);
    }

    @Test
    void steamBalanceScalesBothStagesWithoutChangingTheWaterThrottle() {
        int steam = SteamLoopAccounting.STEAM_PER_WATER;
        assertEquals(400, SteamLoopAccounting.turbineOffer(steam, true, 0, 1));
        assertEquals(200, SteamLoopAccounting.turbineOffer(steam, false, 0, 1));
        assertEquals(100, SteamLoopAccounting.turbineOffer(steam, true, 500, .5F));
        assertEquals(50, SteamLoopAccounting.turbineOffer(steam, false, 500, .5F));
        assertEquals(0, SteamLoopAccounting.turbineOffer(steam, true, 1000, 2));
        assertEquals(0, SteamLoopAccounting.turbineOffer(steam, false, 0, 0));
    }
}
