package com.shipovskijkorp.ic2modernadapter.machine;

import java.util.Set;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ContainerProcessingRulesTest {
    @Test void recyclerUsesOriginalChanceAndBlacklist() {
        assertEquals(8, RecyclerRules.CHANCE);
        for (String id : Set.of("minecraft:glass_pane", "minecraft:stick", "minecraft:snowball", "minecraft:snow", "minecraft:snow_block",
                "ic2ma:wood_scaffold", "ic2ma:reinforced_wood_scaffold", "ic2ma:iron_scaffold", "ic2ma:reinforced_iron_scaffold"))
            assertFalse(RecyclerRules.producesScrap(id),id);
        assertTrue(RecyclerRules.producesScrap("minecraft:cobblestone"));
        assertTrue(RecyclerRules.producesScrap("minecraft:stick",Set.of("minecraft:stick"),Set.of("minecraft:stick")));
        assertFalse(RecyclerRules.producesScrap("minecraft:dirt",Set.of(),Set.of("minecraft:stick")));
    }
    @Test void operationParametersAndUpgradeScaling() {
        assertEquals(new ProcessingUpgradeRates(45,1,1,90,1),ProcessingUpgradeRates.calculate(45,1,45,1,0,0,0));
        assertEquals(new ProcessingUpgradeRates(100,1,2,400,1),ProcessingUpgradeRates.calculate(100,2,200,1,0,0,0));
        assertEquals(new ProcessingUpgradeRates(70,1,3,20410,3),ProcessingUpgradeRates.calculate(100,2,200,1,1,2,2));
        for (int n=0;n<=256;n++) {
            var rates=ProcessingUpgradeRates.calculate(100,2,200,1,n,n,n);
            assertTrue(rates.ticks()>=1 && rates.operations()>=1 && rates.demand()>=1 && rates.capacity()>=rates.demand());
        }
    }
    @Test void partiallyFilledContainersStayInTheSingleInput() {
        assertTrue(BottlerRules.canProcess(1,1,false,false,125));
        assertFalse(BottlerRules.canProcess(2,1,false,true,125));
        assertTrue(BottlerRules.canProcess(64,1,true,true,1000));
        assertFalse(BottlerRules.canProcess(64,1,true,false,1000));
        assertTrue(BottlerRules.canProcess(64,0,true,true,1000));
        assertFalse(BottlerRules.canProcess(1,2,true,true,1000));
        assertFalse(BottlerRules.canProcess(1,1,true,true,0));
        assertFalse(BottlerRules.canProcess(0,1,true,true,1000));
    }
}
