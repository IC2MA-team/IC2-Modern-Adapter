package com.shipovskijkorp.ic2modernadapter.content.item;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class FoamRulesTest {
    @Test void sprayLimitsUseWholeBlocksFromEachTank() {
        assertEquals(0, FoamRules.limit(99, 99, false));
        assertEquals(2, FoamRules.limit(100, 100, false));
        assertEquals(10, FoamRules.limit(8000, 80000, false));
        assertEquals(1, FoamRules.limit(8000, 80000, true));
        assertEquals(1, FoamRules.limit(100, 0, false));
        assertEquals(1, FoamRules.limit(0, 100, true));
    }
    @Test void packIsConsumedFirstWithoutLosingRemainder() {
        assertEquals(350, FoamRules.packUse(350, 4));
        assertEquals(100, FoamRules.packUse(80000, 1));
        assertEquals(0, FoamRules.packUse(0, 10));
        for (int sprayer = 0; sprayer <= 8000; sprayer += 13) {
            for (int pack = 0; pack <= 80000; pack += 137) {
                for (boolean single : new boolean[]{true, false}) {
                    int max = FoamRules.limit(sprayer, pack, single);
                    int cost = max * FoamRules.COST;
                    int fromPack = FoamRules.packUse(pack, max);
                    assertTrue(fromPack <= pack);
                    assertTrue(cost - fromPack <= sprayer);
                    assertTrue(cost <= sprayer + pack);
                }
            }
        }
    }
    @Test void fillingRespectsCapacityAndHandlesPartialAmounts() {
        assertEquals(1, FoamRules.accepted(7999, 8000, 1000));
        assertEquals(400, FoamRules.accepted(79600, 80000, 1000));
        assertEquals(0, FoamRules.accepted(80000, 80000, 1000));
        assertEquals(0, FoamRules.accepted(10, 8000, -5));
    }
    @Test void curingMatchesLightAndReinforcement() {
        for (int light = 0; light <= 15; light++) {
            assertEquals(1.0 / (6000 * (16 - light)), FoamRules.cureChance(light, false));
            assertEquals(FoamRules.cureChance(light, false) / 2, FoamRules.cureChance(light, true));
        }
    }
}
