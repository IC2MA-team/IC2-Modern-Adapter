package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackRules.Type.*;

class JetpackRulesTest {
    @Test void classicFuelAndEnergyCosts() {
        assertEquals(2, BIOGAS.cost(false));
        assertEquals(1, BIOGAS.cost(true));
        assertEquals(8, ELECTRIC.cost(false));
        assertEquals(7, ELECTRIC.cost(true));
    }
    @Test void thrustDropsOnlyInLastTwentyAndFivePercent() {
        assertEquals(1F, JetpackRules.power(BIOGAS, 6000, 30000), 1e-6F);
        assertEquals(.5F, JetpackRules.power(BIOGAS, 3000, 30000), 1e-6F);
        assertEquals(.7F, JetpackRules.power(ELECTRIC, 1500, 30000), 1e-6F);
        assertEquals(.35F, JetpackRules.power(ELECTRIC, 750, 30000), 1e-6F);
        assertEquals(0F, JetpackRules.power(ELECTRIC, 0, 30000));
    }
    @Test void thrustFallsNearDimensionCeiling() {
        assertEquals(1F, JetpackRules.altitudePower(BIOGAS, 1F, 295, 320), 1e-6F);
        assertEquals(.4F, JetpackRules.altitudePower(BIOGAS, 1F, 310, 320), 1e-6F);
        assertEquals(0F, JetpackRules.altitudePower(BIOGAS, 1F, 321, 320));
        assertEquals(0F, JetpackRules.altitudePower(ELECTRIC, .7F, 251, 320));
    }
    @Test void hoverDoesNotAbruptlyRemoveUpwardMomentum() {
        assertEquals(.4, JetpackRules.vertical(BIOGAS, 1, .4, true, false, false), 1e-6);
        assertEquals(.2, JetpackRules.vertical(BIOGAS, 1, .1, true, true, false), 1e-6);
        assertEquals(-.1, JetpackRules.vertical(ELECTRIC, .7F, -.2, true, false, true), 1e-6);
        assertEquals(.6, JetpackRules.vertical(BIOGAS, 1, .55, false, true, false), 1e-6);
    }
    @Test void fuelTankCannotOverflowOrProduceFuel() {
        assertEquals(1_000, JetpackRules.accepted(29_000, 8_000));
        assertEquals(0, JetpackRules.accepted(30_000, 1));
        assertEquals(8_000, JetpackRules.drained(30_000, 8_000));
        assertEquals(1, JetpackRules.drained(1, 2));
        assertEquals(0, JetpackRules.drained(0, 2));
        assertEquals(0, JetpackRules.accepted(1, -1));
    }
    @Test void originalCraftOutputIsEmpty() {
        assertEquals(0, JetpackRules.fuelForRecipeDamage(27));
        assertEquals(27, JetpackRules.recipeDamage(0));
        assertEquals(1, JetpackRules.recipeDamage(30_000));
        for (int damage = 1; damage <= 27; damage++)
            assertEquals(damage, JetpackRules.recipeDamage(JetpackRules.fuelForRecipeDamage(damage)));
    }
}
