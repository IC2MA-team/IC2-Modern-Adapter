package com.shipovskijkorp.ic2modernadapter.reactor;

/** Long-running deterministic checks for layouts and wear across entire fuel lifetimes. */
public final class ReactorEnduranceChecks {
    private static int checks;
    private static long cycles;
    private static void check(String msg, boolean ok) {
        if (!ok) throw new AssertionError(msg);
        checks++;
    }
    private static void eq(String msg, double got, double expected) {
        check(msg + ": " + got + " != " + expected, Math.abs(got-expected) < .001);
    }
    private static ReactorCycle.Cell[] grid() { return new ReactorCycle.Cell[ReactorCycle.SLOTS]; }
    private static void put(ReactorCycle.Cell[] g, int x, int y, String path) {
        g[y * ReactorCycle.COLS + x] = new ReactorCycle.Cell(path,0,1);
    }
    private static ReactorCycle.Result cycle(ReactorCycle.Cell[] g, int width, int heat, boolean powered, boolean fluid) {
        cycles++;
        return new ReactorCycle(g,width,heat,powered,fluid).run();
    }
    private static void single(String path, int width, int initialHeat, boolean fluid, float eu, int generatedHeat) {
        var g=grid(); put(g,0,0,path); put(g,1,0,"advanced_heat_vent");
        var spec=ReactorComponent.find(path); int heat=initialHeat;
        double total=0; long vented=0;
        for (int i=0;i<spec.capacity();i++) {
            var result=cycle(g,width,heat,true,fluid);
            heat=result.heat(); total+=result.euPerTick()*20; vented+=result.emittedHeat();
            if (heat!=initialHeat || g[1]==null || g[1].damage()!=0) throw new AssertionError("stable layout at " + i);
            if (i<spec.capacity()-1 && g[0].damage()!=i+1) throw new AssertionError("fuel lifetime at " + i);
        }
        check("depleted " + path,g[0].path().equals(spec.depletedKey()));
        eq("lifetime EU " + path,total,eu*20D*spec.capacity());
        eq("lifetime vented heat " + path,vented,(long)generatedHeat*spec.capacity());
        var stopped=cycle(g,width,heat,true,fluid);
        eq("no energy after depletion",stopped.euPerTick(),0);
        check("depleted stack remains",g[0].path().equals(spec.depletedKey()));
    }
    public static void main(String[] args) {
        checks=0; cycles=0;
        for (String path : ReactorComponent.paths()) {
            var spec=ReactorComponent.find(path);
            if (spec.kind()!=ReactorComponent.Kind.FUEL) continue;
            eq(path + " fresh metadata",spec.recipeMetadata(0),0);
            eq(path + " first cycle metadata",spec.recipeMetadata(1),1);
            eq(path + " nearly depleted metadata",spec.recipeMetadata(spec.capacity()-1),1);
        }
        // Every supported chamber width, and full MOX cycles in both energy modes.
        for(int width=3;width<=9;width++) single("uranium_fuel_rod",width,0,false,5,4);
        single("mox_fuel_rod",9,5000,false,15,4);
        single("mox_fuel_rod",9,5001,true,0,8);
        // Adjacent fuel rods: last electrical pass is order-sensitive because the first
        // exhausted rod is replaced before the second rod's electrical pass.
        var g=grid(); put(g,0,0,"uranium_fuel_rod"); put(g,1,0,"uranium_fuel_rod");
        put(g,0,1,"advanced_heat_vent"); put(g,1,1,"advanced_heat_vent");
        long energy=0, heat=0;
        for(int i=0;i<20000;i++) {
            var x=cycle(g,3,0,true,false);
            energy+=Math.round(x.euPerTick()*20); heat+=x.emittedHeat();
            if(x.heat()!=0 || g[9].damage()!=0 || g[10].damage()!=0) throw new AssertionError("pair not stable");
        }
        eq("adjacent pair lifetime EU",energy,7_999_900); eq("adjacent pair lifetime heat",heat,480_000);
        check("both rods depleted",g[0].path().equals("depleted_uranium_fuel_rod")&&g[1].path().equals("depleted_uranium_fuel_rod"));
        // Quad fuel with four advanced vents and eight component vents in a full grid.
        g=grid(); put(g,4,2,"quad_uranium_fuel_rod");
        for(int[] p:new int[][]{{3,2},{5,2},{4,1},{4,3}}) put(g,p[0],p[1],"advanced_heat_vent");
        for(int[] p:new int[][]{{2,2},{6,2},{4,0},{4,4},{3,1},{5,1},{3,3},{5,3}}) put(g,p[0],p[1],"component_heat_vent");
        energy=0; heat=0;
        for(int i=0;i<20000;i++) {
            var x=cycle(g,9,0,true,false);
            energy+=Math.round(x.euPerTick()*20); heat+=x.emittedHeat();
            if(x.heat()!=0) throw new AssertionError("quad hull heating");
            for(int j:new int[]{21,23,13,31}) if(g[j]==null||g[j].damage()>48) throw new AssertionError("quad vent failed");
        }
        eq("quad full cycle EU",energy,24_000_000);
        check("quad depleted",g[22].path().equals("depleted_quad_uranium_fuel_rod"));
        for(int i=0;i<20;i++) heat+=cycle(g,9,0,false,false).emittedHeat();
        eq("quad total dissipated heat",heat,1_920_000);
        // Shutdown does not consume any fuel and retains its internal wear.
        g=grid(); put(g,0,0,"dual_mox_fuel_rod");
        for(int i=0;i<50;i++) cycle(g,3,0,false,false);
        eq("unpowered fuel wear",g[0].damage(),0);
        System.out.println("Reactor endurance checks passed: " + checks + "; simulated cycles: " + cycles);
    }
}
