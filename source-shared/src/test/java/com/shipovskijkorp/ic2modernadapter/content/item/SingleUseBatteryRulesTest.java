package com.shipovskijkorp.ic2modernadapter.content.item;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class SingleUseBatteryRulesTest {
    @Test void emptyOrIneligibleHotbarDoesNotConsumeBattery() {
        assertEquals(0,SingleUseBatteryRules.distribute(1200,(slot,remaining)->0));
    }
    @Test void chargesHotbarInOrderAndStopsAtCapacity() {
        List<Long> slots = new ArrayList<>();
        assertEquals(1200,SingleUseBatteryRules.distribute(1200,(slot,remaining)->{
            slots.add(slot);
            return Math.min(remaining,slot==0?0:700);
        }));
        assertEquals(List.of(0L,1L,2L),slots);
    }
    @Test void partiallyUsedBatteryIsStillIndivisible() {
        assertEquals(30,SingleUseBatteryRules.distribute(1200,(slot,remaining)->slot==8?30:0));
    }
}
