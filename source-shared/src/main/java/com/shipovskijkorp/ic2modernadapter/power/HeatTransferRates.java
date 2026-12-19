package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;

/** HU per millibucket, shared by the heat exchanger and the corresponding heating recipes. */
public final class HeatTransferRates {
    private static final String CONFIG = "balance/energy/fluidconversion/";

    private HeatTransferRates() { }

    public static int hotCoolantHuPerMb() { return rate("heatExchangerHotCoolant", 20); }
    public static int hotWaterHuPerMb() { return rate("heatExchangerWater", 1); }
    public static int lavaHuPerMb() { return rate("heatExchangerLava", 20); }

    private static int rate(String key, int base) {
        return (int) Math.round(base * GeneralConfig.number(CONFIG + key, 1, 0, 100));
    }
}
