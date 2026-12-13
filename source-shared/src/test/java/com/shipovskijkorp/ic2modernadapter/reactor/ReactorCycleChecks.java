package com.shipovskijkorp.ic2modernadapter.reactor;

/** Runs without a game runtime or external dependencies. */
public final class ReactorCycleChecks {
    private static int checks;
    private static ReactorCycle.Cell[] grid() { return new ReactorCycle.Cell[54]; }
    private static void cell(ReactorCycle.Cell[] g, int i, String path, int wear) { g[i] = new ReactorCycle.Cell(path, wear, 1); }
    private static ReactorCycle.Result run(ReactorCycle.Cell[] g, int heat, boolean running, boolean fluid) { return new ReactorCycle(g, 9, heat, running, fluid).run(); }
    private static void eq(String what, double actual, double expected) {
        if (Math.abs(actual-expected)>0.001) throw new AssertionError(what + ": " + actual + " != " + expected);
        checks++;
    }
    private static void yes(String what, boolean result) { if (!result) throw new AssertionError(what); checks++; }
    public static void main(String[] args) {
        checks=0;
        for (int i=0;i<3;i++) {
            var g=grid(); cell(g,0,new String[]{"uranium_fuel_rod","dual_uranium_fuel_rod","quad_uranium_fuel_rod"}[i],0);
            var r=run(g,0,true,false);
            eq("isolated fuel EU/t",r.euPerTick(),new int[]{5,20,60}[i]);
            eq("isolated fuel heat",r.heat(),new int[]{4,24,96}[i]);
            eq("one fuel wear per cycle",g[0].damage(),1);
        }
        var g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"uranium_fuel_rod",0);
        var r=run(g,0,true,false); eq("adjacent pulses",r.euPerTick(),20); eq("adjacent heat",r.heat(),24);
        g=grid(); cell(g,8,"uranium_fuel_rod",0); cell(g,9,"uranium_fuel_rod",0);
        r=run(g,0,true,false); eq("no row wrapping",r.euPerTick(),10);
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,10,"uranium_fuel_rod",0);
        r=run(g,0,true,false); eq("no diagonal pulses",r.euPerTick(),10);
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"neutron_reflector",0);
        r=run(g,0,true,false); eq("reflected EU",r.euPerTick(),10); eq("reflected heat",r.heat(),12); eq("reflector wear",g[1].damage(),1);
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"heat_vent",0);
        r=run(g,0,true,false); eq("vent takes fuel heat",r.heat(),0); eq("vent emission",r.emittedHeat(),4);
        g=grid(); cell(g,0,"uranium_fuel_rod",17); cell(g,1,"reactor_heat_vent",0);
        r=run(g,100,false,false); eq("shutdown cooling",r.heat(),95); eq("shutdown energy",r.euPerTick(),0); eq("shutdown wear",g[0].damage(),17);
        g=grid(); cell(g,0,"heat_plating",0); cell(g,1,"containment_plating",0);
        r=run(g,0,true,false); eq("hull capacity",r.maxHeat(),12500); eq("effect multiplier",r.effectModifier(),.891);
        g=grid(); cell(g,0,"mox_fuel_rod",0); r=run(g,5000,true,false); eq("MOX hot generation",r.euPerTick(),15.008);
        g=grid(); cell(g,0,"mox_fuel_rod",0); r=run(g,5001,true,true); eq("fluid MOX extra heat",r.heat(),5009); eq("fluid EU disabled",r.euPerTick(),0);
        g=grid(); cell(g,0,"uranium_fuel_rod",19999); r=run(g,0,true,false); yes("depleted uranium",g[0].path().equals("depleted_uranium_fuel_rod"));
        g=grid(); cell(g,0,"quad_mox_fuel_rod",9999); r=run(g,0,true,false); yes("depleted MOX",g[0].path().equals("depleted_quad_mox_fuel_rod"));
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"rsh_condensator",19998); r=run(g,0,true,false); eq("condensator saturation",g[1].damage(),20000); eq("excess heat",r.heat(),2);
        g=grid(); cell(g,0,"reactor_heat_exchanger",0); r=run(g,1000,false,false); eq("exchanger takes hull heat",r.heat(),928); eq("exchanger stores heat",g[0].damage(),72);
        g=grid(); cell(g,3,"quad_uranium_fuel_rod",0); r=new ReactorCycle(g,3,0,true,false).run(); eq("inactive column",r.euPerTick(),0);
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"depleted_isotope_fuel_rod",9999); r=run(g,0,true,false); yes("isotope enrichment",g[1].path().equals("re_enriched_uranium_fuel_rod"));
        eq("component definitions",ReactorComponent.paths().size(),29);
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"lithium_fuel_rod",0);
        r=run(g,0,true,false); eq("cold lithium does not breed",g[1].damage(),0);
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"lithium_fuel_rod",0);
        r=run(g,3000,true,false); eq("hot lithium breeding",g[1].damage(),1);
        g=grid(); cell(g,0,"uranium_fuel_rod",0); cell(g,1,"lithium_fuel_rod",9999);
        r=run(g,3000,true,false); yes("tritium output",g[1].path().equals("tritium_fuel_rod"));
        r=run(g,3000,true,false); yes("tritium remains in grid",g[1].path().equals("tritium_fuel_rod"));
        g=grid(); cell(g,0,"lithium_fuel_rod",10000); r=run(g,0,false,false);
        yes("legacy saturated lithium",g[0].path().equals("tritium_fuel_rod"));
        g=grid(); cell(g,0,"uranium_fuel_rod",19999); r=run(g,0,true,true);
        yes("last fluid fuel cycle active",r.generating()); yes("depleted cell stays",g[0].path().equals("depleted_uranium_fuel_rod"));
        r=run(g,0,true,true); yes("no generation with depleted fuel",!r.generating());
        yes("depleted cell remains",g[0].path().equals("depleted_uranium_fuel_rod"));
        var up=ReactorPortUpgrade.of("fluid_pulling_upgrade",1,0);
        yes("pulling upgrade",up.pulling()); eq("base rate",up.rate(),50);
        for(int i=1;i<=5;i++) eq("stack rate",ReactorPortUpgrade.of("fluid_ejector_upgrade",i,0).rate(),50 << (2*(i-1)));
        up=ReactorPortUpgrade.of("fluid_ejector_upgrade",64,3); eq("rate capped",up.rate(),12800);
        yes("configured side",up.allows(2)&&!up.allows(3)&&!up.pulling());
        yes("unconfigured sides",ReactorPortUpgrade.of("fluid_pulling_upgrade",1,0).allows(5));
        yes("invalid upgrade rejected",ReactorPortUpgrade.of("overclocker_upgrade",1,0)==null);
        var h=ReactorHeatConversion.convert(10,0,100,100,20);
        eq("coolant conversion",h.consumedMb(),20); eq("coolant HU",h.emittedHu(),400); eq("no returned heat",h.returnedHeat(),0);
        h=ReactorHeatConversion.convert(10,0,1000,1000,1); eq("water conversion",h.consumedMb(),400);
        h=ReactorHeatConversion.convert(10,0,1,100,20); eq("limited cold",h.consumedMb(),1); eq("returned heat",h.returnedHeat(),9); eq("fraction retained",h.remainderHu(),20);
        h=ReactorHeatConversion.convert(1,20,3,100,20); eq("retained fraction converted",h.emittedHu(),60);
        h=ReactorHeatConversion.convert(10,0,100,0,20); eq("full output",h.consumedMb(),0); eq("full output returns heat",h.returnedHeat(),10);
        h=ReactorHeatConversion.convert(10,0,0,100,20); eq("empty input returns heat",h.returnedHeat(),10);
        g=grid(); cell(g,0,"quad_uranium_fuel_rod",0); cell(g,1,"neutron_reflector",0); cell(g,2,"containment_plating",0);
        r=run(g,0,false,false); eq("fuel reflector and plating blast influence",ReactorCycle.explosionPower(g,r.effectModifier()),17*.9*.9);
        g=grid(); g[0]=new ReactorCycle.Cell("heatpack",0,1);
        eq("small heatpack influence is multiplicative",ReactorCycle.explosionPower(g,1),1);
        g[0]=new ReactorCycle.Cell("heatpack",0,10);
        eq("large heatpack influence is additive",ReactorCycle.explosionPower(g,1),11);
        g=grid(); cell(g,0,"overclocked_heat_vent",995);
        r=run(g,100,false,true); yes("overloaded vent destroyed",g[0]==null);
        eq("burnt vent final emission",r.emittedHeat(),20); eq("burnt vent hull intake",r.heat(),64);
        System.out.println("Reactor regression checks passed: " + checks);
    }
}
