package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;

/** Pure balance rules for the pump, thermal generators and teleporter. */
public final class UtilityRules {
    private UtilityRules() {}
    public static final int PUMP_SOURCE_LIMIT=64;
    public static final int PUMP_AMOUNT=1000;
    public static final int PUMP_TICKS=20;
    public static final int TELEPORT_COOLDOWN=20;
    public record HeatFuel(int huPerMb,int maxHuPerTick) {}
    public static HeatFuel fluidHeat(String id) {
        int perMb, rate;
        double multiplier;
        switch(id) {
            case "ic2ma:biomass" -> {perMb=16;rate=16;multiplier=GeneralConfig.heat("semiFluidBiomass");}
            case "ic2ma:biogas" -> {perMb=64;rate=32;multiplier=GeneralConfig.heat("semiFluidBiogas");}
            case "ic2ma:creosote" -> {perMb=12;rate=6;multiplier=1;}
            default -> {return null;}
        }
        return new HeatFuel((int)Math.round(perMb*multiplier),(int)Math.round(rate*multiplier));
    }
    public static int solidHeat() { return (int)Math.round(20 * GeneralConfig.heat("solid")); }
    public static int isotopeHeat(int pellets) {
        return pellets<=0?0:(int)Math.floor((2<<Math.min(5,pellets-1))*GeneralConfig.heat("radioisotope"));
    }
    public static int distillerInterval(float temperature) {return distillerInterval(temperature,"");}
    public static int distillerInterval(float temperature,String biome) {
        if(temperature>=1f||biome.contains("desert")||biome.contains("badlands"))return 36;
        if(temperature<=.15f||biome.contains("snow")||biome.contains("frozen")||biome.contains("ice"))return 144;
        return 72;
    }
    public static boolean distillerCanWork(int water, int distilledWater, int capacity, double skyLight) {
        return water > 0 && distilledWater < capacity && skyLight > 0.5;
    }
    public static long teleportCost(long weight,double distance) {
        if(weight<=0||!Double.isFinite(distance)||distance<0)return 0;
        return (long)Math.min(Integer.MAX_VALUE,weight*Math.pow(distance+10,.7)*5);
    }
    /** Plan a balanced, all-or-nothing withdrawal from adjacent storage blocks. */
    public static long[] teleportWithdrawals(long cost, long... balances) {
        if (cost <= 0) return null;
        long needed = cost;
        for (long balance : balances) needed -= Math.min(needed, Math.max(0, balance));
        if (needed != 0) return null;
        long[] taken = new long[balances.length];
        long remaining = cost;
        while (remaining > 0) {
            int active = 0;
            for (int i = 0; i < balances.length; i++) if (balances[i] > taken[i]) active++;
            if (active == 0) throw new IllegalStateException("Teleport energy plan exhausted");
            long share = remaining / active + (remaining % active == 0 ? 0 : 1);
            for (int i = 0; i < balances.length && remaining > 0; i++) {
                long n = Math.min(remaining, Math.min(share, Math.max(0, balances[i] - taken[i])));
                taken[i] += n;
                remaining -= n;
            }
        }
        return taken;
    }
    /** Prefer elevated landing, then try the top surface for low ceilings. */
    public static double teleportLandingY(int blockY, java.util.function.DoublePredicate clear) {
        if (clear.test(blockY + 1.5)) return blockY + 1.5;
        if (clear.test(blockY + 1.0)) return blockY + 1.0;
        return Double.NaN;
    }
    public static int stackWeight(int count,int max) {return max<=0?0:100*Math.max(0,count)/max;}
    public static double stirlingRatio() {return .5*GeneralConfig.generator("Stirling");}
    public static long euFromHeat(int hu,double ratio) {return hu<=0||ratio<=0?0:(long)Math.floor(hu*ratio);}
    public static int heatForEu(long eu,double ratio) {return eu<=0||ratio<=0?0:(int)Math.min(Integer.MAX_VALUE,Math.ceil(eu/ratio));}
}
