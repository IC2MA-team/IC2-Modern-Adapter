package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import java.util.Map;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class UtilityRulesTest {
    @Test void defaultHeatFuelAndPelletBalance() {
        assertEquals(new UtilityRules.HeatFuel(16, 16), UtilityRules.fluidHeat("ic2ma:biomass"));
        assertEquals(new UtilityRules.HeatFuel(64, 32), UtilityRules.fluidHeat("ic2ma:biogas"));
        assertEquals(new UtilityRules.HeatFuel(12, 6), UtilityRules.fluidHeat("ic2ma:creosote"));
        assertEquals(null, UtilityRules.fluidHeat("minecraft:water"));
        assertEquals(0, UtilityRules.isotopeHeat(0));
        for (int pellets = 1; pellets <= 6; pellets++) {
            assertEquals(2 << (pellets - 1), UtilityRules.isotopeHeat(pellets));
        }
        assertEquals(64, UtilityRules.isotopeHeat(20));
    }

    @Test void stirlingNeverRequiresMoreHeatThanOriginallyOffered() {
        for (int hu = 0; hu <= 128; hu++) {
            for (double ratio : new double[]{0.25, 0.5, 1, 1.5, 2}) {
                long eu = UtilityRules.euFromHeat(hu, ratio);
                int required = UtilityRules.heatForEu(eu, ratio);
                assertTrue(required <= hu);
                assertTrue(UtilityRules.euFromHeat(required, ratio) >= eu);
            }
        }
    }

    @Test void environmentalAndTeleportRules() {
        assertEquals(36, UtilityRules.distillerInterval(1));
        assertEquals(72, UtilityRules.distillerInterval(.5f));
        assertEquals(144, UtilityRules.distillerInterval(.1f));
        assertEquals(36, UtilityRules.distillerInterval(.5f, "desert"));
        assertEquals(144, UtilityRules.distillerInterval(.5f, "frozen_ocean"));
        assertEquals(0L, UtilityRules.teleportCost(0, 10));
        assertEquals(0L, UtilityRules.teleportCost(1000, -1));
        assertEquals(0L, UtilityRules.teleportCost(1000, Double.NaN));
        assertTrue(UtilityRules.teleportCost(1000, 100) > UtilityRules.teleportCost(1000, 10));
        assertEquals(100, UtilityRules.stackWeight(64, 64));
        assertEquals(50, UtilityRules.stackWeight(32, 64));
    }

    @Test void distillerRequiresWaterFreeOutputAndMoreThanHalfSunlight() {
        assertFalse(UtilityRules.distillerCanWork(0, 0, 10000, 1));
        assertFalse(UtilityRules.distillerCanWork(10000, 10000, 10000, 1));
        assertFalse(UtilityRules.distillerCanWork(1, 9999, 10000, .5));
        assertTrue(UtilityRules.distillerCanWork(1, 9999, 10000, Math.nextUp(.5)));
        assertTrue(UtilityRules.distillerCanWork(10000, 0, 10000, 1));
    }

    @Test void iniSectionsCommentsAndInvalidLines() {
        assertEquals(Map.of("a/x", "2.5", "a/y", "false", "b/x", "3"),
                GeneralConfig.parse(";comment\n[a]\nx=2.5 ; note\ny=false\n[b]\nx=3\ninvalid"));
    }
}
