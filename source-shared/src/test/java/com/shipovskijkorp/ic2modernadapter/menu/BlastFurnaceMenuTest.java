package com.shipovskijkorp.ic2modernadapter.menu;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;
import net.minecraft.world.inventory.SimpleContainerData;
import org.junit.jupiter.api.Test;

class BlastFurnaceMenuTest {
    @Test void heatAndProgressSurviveSignedShortNetworkWords() {
        var state = new SimpleContainerData(BlastFurnaceMenu.DATA_COUNT);
        var received = new SimpleContainerData(BlastFurnaceMenu.DATA_COUNT);
        state.set(BlastFurnaceMenu.HEAT, 50_100);
        state.set(BlastFurnaceMenu.AIR, 8_000);
        state.set(BlastFurnaceMenu.PROGRESS, 5_999);
        state.set(BlastFurnaceMenu.DURATION, 6_000);
        var encoder = new WideContainerData(state);
        var decoder = new WideContainerData(received);
        assertTrue(encoder.get(BlastFurnaceMenu.HEAT * 2) < 0);
        for (int i = 0; i < encoder.getCount(); i++) decoder.set(i, (short) encoder.get(i));
        for (int i = 0; i < state.getCount(); i++) assertEquals(state.get(i), received.get(i));
    }

    @Test void putsSeparateAirAndProductOutputsInTheSevenSlotLayout() {
        assertEquals(List.of(
                new BlastFurnaceMenu.Position(56, 25, true),
                new BlastFurnaceMenu.Position(8, 53, true),
                new BlastFurnaceMenu.Position(26, 53, false),
                new BlastFurnaceMenu.Position(112, 25, false),
                new BlastFurnaceMenu.Position(112, 43, false),
                new BlastFurnaceMenu.Position(152, 8, true),
                new BlastFurnaceMenu.Position(152, 26, true)), BlastFurnaceMenu.POSITIONS);
        assertEquals(84, BlastFurnaceMenu.INVENTORY_Y);
    }
}
