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
    @Test void upgradesSetCapacityAndTierWithoutOverflow() {
        assertEquals(100, MagnetizerRules.capacity(0));
        assertEquals(10_100, MagnetizerRules.capacity(1));
        assertEquals(2_560_100, MagnetizerRules.capacity(256));
        assertEquals(2_560_100, MagnetizerRules.capacity(Integer.MAX_VALUE));
        assertEquals(1, MagnetizerRules.tier(0));
        assertEquals(2, MagnetizerRules.tier(1));
        assertEquals(257, MagnetizerRules.tier(256));
        assertTrue(MagnetizerRules.MAX_STORED_UNITS > Integer.MAX_VALUE);
    }
    @Test void capacityRemovalAndConsumablesCanLeaveAnOverfullBuffer() {
        long stored = 800L * MagnetizerRules.UNITS_PER_EU;
        assertEquals(0, MagnetizerRules.freeUnits(stored, 100));
        assertEquals(0, MagnetizerRules.acceptedEu(32, stored, 100));
        assertEquals(13, MagnetizerRules.gaugeHeight(800, 100));
        assertEquals(6, MagnetizerRules.acceptedEu(32, 93L * MagnetizerRules.UNITS_PER_EU + 1, 100));
        assertEquals(100, MagnetizerRules.acceptedEu(Long.MAX_VALUE, 0, 100));
    }
    @Test void onlyOriginalUpgradesAreAccepted() {
        for (String id : new String[]{"overclocker_upgrade", "redstone_inverter_upgrade", "transformer_upgrade", "energy_storage_upgrade"})
            assertTrue(MagnetizerRules.acceptsUpgrade(id), id);
        for (String id : new String[]{"ejector_upgrade", "advanced_ejector_upgrade", "pulling_upgrade", "advanced_pulling_upgrade", "fluid_ejector_upgrade", "fluid_pulling_upgrade", "remote_interface_upgrade", ""})
            assertFalse(MagnetizerRules.acceptsUpgrade(id), id);
    }
    @Test void comparatorReadsDischargeSlotFullnessNotEnergy() {
        assertEquals(0, MagnetizerRules.comparator(0, 64));
        assertEquals(1, MagnetizerRules.comparator(1, 64));
        assertEquals(8, MagnetizerRules.comparator(32, 64));
        assertEquals(15, MagnetizerRules.comparator(64, 64));
        assertEquals(15, MagnetizerRules.comparator(1, 1));
    }
}
