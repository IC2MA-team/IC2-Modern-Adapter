package com.shipovskijkorp.ic2modernadapter.magnetizer;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class MagnetizerRulesTest {
    @Test void costRemainsTwoEuForAnyNumberOfProviders() {
        for (int n=1;n<=8;n++) assertEquals(MagnetizerRules.BOOST_UNITS, n*MagnetizerRules.share(n));
        assertThrows(IllegalArgumentException.class, () -> MagnetizerRules.share(0));
        assertThrows(IllegalArgumentException.class, () -> MagnetizerRules.share(9));
    }
    @Test void boostSpeedAndDescendingMatchOriginal() {
        assertEquals(0.075*1.03, MagnetizerRules.vertical(0,true,false,false,false),1e-10);
        assertEquals(0.5, MagnetizerRules.vertical(2,true,false,false,false));
        assertEquals(1.5, MagnetizerRules.vertical(2,true,false,true,false));
        assertEquals(0.1, MagnetizerRules.vertical(2,true,false,true,true));
        assertEquals(-0.7, MagnetizerRules.vertical(-0.7,true,true,true,false));
        assertEquals(-0.7, MagnetizerRules.vertical(-0.7,false,false,true,false));
    }
}
