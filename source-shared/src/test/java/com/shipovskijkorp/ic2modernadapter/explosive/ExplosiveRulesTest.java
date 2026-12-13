package com.shipovskijkorp.ic2modernadapter.explosive;
import com.shipovskijkorp.ic2modernadapter.boat.BoatKind;
import com.shipovskijkorp.ic2modernadapter.development.InDevContent;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ExplosiveRulesTest {
    @Test void nukeRequiresAnOutsideChargeAndObeysConfiguredLimit() {
        assertFalse(NukeRules.charge(0,"plutonium",64,60).armed());
        assertEquals(20F,NukeRules.charge(64,"",0,60).power(),.0001F);
        assertEquals(20F,NukeRules.charge(64,"plutonium",64,20).power(),.0001F);
        assertEquals(0,NukeRules.charge(64,"invalid",64,60).radiation());
        assertEquals(384,NukeRules.charge(64,"uranium_block",1,60).radiation());
        assertEquals(60F,NukeRules.charge(64,"plutonium",64,1000).power(),.0001F);
        assertFalse(NukeRules.charge(64,"uranium_235",64,0).armed());
    }
    @Test void boatKindsRetainOriginalRepairAndPowerProperties() {
        assertEquals("broken_rubber_boat",BoatKind.RUBBER.fallDrop);
        assertEquals("carbon_boat",BoatKind.CARBON.fallDrop);
        assertEquals(.25,BoatKind.ELECTRIC.acceleration(false));assertEquals(1.5,BoatKind.ELECTRIC.acceleration(true));
        assertTrue(BoatKind.ELECTRIC.lavaSafe());assertFalse(BoatKind.RUBBER.lavaSafe());
    }
    @Test void allFiveCompletedItemsAreInReleaseTab() {
        for(var k:BoatKind.values())assertFalse(InDevContent.isItem("ic2ma",k.id));
        for(var k:ExplosiveKind.values())assertFalse(InDevContent.isItem("ic2ma",k.id));
    }
}
