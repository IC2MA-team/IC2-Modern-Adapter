package com.shipovskijkorp.ic2modernadapter.explosive;

import java.util.Set;

/** IC2 Experimental game balance. All inputs are virtual item IDs and stack counts. */
public final class NukeRules {
    public static final float MAX_BLAST=60F;
    public record Charge(float power,int radiation) { public boolean armed() { return power>0; } }
    private static final Set<String> CORES=Set.of("uranium_block","uranium_238","small_uranium_235","uranium_235","small_plutonium","plutonium");
    public static boolean acceptsCore(String path) { return path!=null && CORES.contains(path); }
    public static Charge charge(int outer,String core,int amount,double limit) {
        int shell=Math.max(0,Math.min(64,outer)), inner=Math.max(0,Math.min(64,amount));
        if(shell==0) return new Charge(0,0);
        double power=5*Math.cbrt(shell);
        int radiation=0;
        if(inner>0 && acceptsCore(core)) switch(core) {
            case "uranium_block" -> radiation=shell*6;
            case "uranium_238" -> radiation=shell;
            case "small_uranium_235" -> { radiation=shell*2; if(shell>=64) power+=Math.pow(inner,1.6)/18; }
            case "uranium_235" -> { radiation=shell*2; if(shell>=32) power+=.5*Math.pow(inner,1.4); }
            case "small_plutonium" -> { radiation=shell*3; if(shell>=32) power+=inner*inner/18.0; }
            case "plutonium" -> { radiation=shell*4; if(shell>=16) power+=.5*Math.pow(inner,1.8); }
            default -> { }
        }
        return new Charge((float)Math.min(power,Math.max(0,Math.min(MAX_BLAST,Double.isFinite(limit)?limit:MAX_BLAST))),radiation);
    }
    private NukeRules() {}
}
