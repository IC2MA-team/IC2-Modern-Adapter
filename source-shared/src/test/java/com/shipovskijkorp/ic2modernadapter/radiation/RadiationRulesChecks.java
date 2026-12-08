package com.shipovskijkorp.ic2modernadapter.radiation;

public final class RadiationRulesChecks {
    private static int checks;
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
        checks++;
    }
    public static void main(String[] args) {
        checks=0;
        check(RadiationRules.damage(0)==.5F,"low amplifier damage");
        check(RadiationRules.damage(90)==.5F,"integer damage division");
        check(RadiationRules.damage(100)==1.5F,"fuel rod damage");
        check(RadiationRules.damage(199)==1.5F,"integer damage division high");
        check(RadiationRules.damage(200)==2.5F,"two full damage levels");
        check(RadiationRules.ticks(25,0),"iodine-reduced interval");
        check(!RadiationRules.ticks(24,0),"interval not elapsed");
        check(RadiationRules.ticks(1,90),"original high-amplifier cadence");
        check(RadiationRules.ticks(1,100),"original fuel cadence");
        check(RadiationRules.quantumTreatmentCost(0)==10_000,"helmet base cost");
        check(RadiationRules.quantumTreatmentCost(90)==910_000,"helmet U238 cost");
        check(RadiationRules.quantumTreatmentCost(100)==1_010_000,"helmet fuel cost");
        for (int i=0;i<16;i++) check(RadiationRules.completeProtection((i&1)!=0,(i&2)!=0,(i&4)!=0,(i&8)!=0)==(i==15),"armor coverage "+i);
        System.out.println("Radiation regression checks passed: "+checks);
    }
}
