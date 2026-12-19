package com.shipovskijkorp.ic2modernadapter.power;

/** Unit conversions shared by the IC2 boiler, turbine and condenser. */
final class SteamLoopAccounting {
    static final int STEAM_PER_WATER = 100;
    static final int CONDENSER_BATCH_WATER = 100;
    static final int CONDENSER_BATCH_STEAM = CONDENSER_BATCH_WATER * STEAM_PER_WATER;
    private static final int TURBINE_WATER_CAPACITY = 1_000;

    private SteamLoopAccounting() { }

    static int turbineCondensation(int steamMb, boolean superheated) {
        return superheated ? 0 : steamMb / 10;
    }

    static int turbineOffer(int steamMb, boolean superheated, int retainedWaterMb, float balance) {
        float throttle = 1.0F - retainedWaterMb / (float) TURBINE_WATER_CAPACITY;
        return (int) (steamMb * (superheated ? 4 : 2) * throttle * balance);
    }
}
