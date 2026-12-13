package com.shipovskijkorp.ic2modernadapter.tesla;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class TeslaRulesTest {
    @Test void energyBudgetAndPulseBoundaries() {
        assertEquals(32,TeslaRules.INTERVAL);
        assertEquals(2,TeslaRules.TIER);
        for (int stored=1;stored<=TeslaRules.CAPACITY;stored++) {
            int remaining=stored-TeslaRules.STANDBY, damage=TeslaRules.damage(remaining);
            assertEquals(remaining/400,damage);
            assertTrue(TeslaRules.cost(damage)<=remaining);
            assertTrue(remaining-TeslaRules.cost(damage)<400);
        }
        assertEquals(0,TeslaRules.damage(399));
        assertEquals(1,TeslaRules.damage(400));
        assertEquals(24,TeslaRules.damage(9999));
    }
}
