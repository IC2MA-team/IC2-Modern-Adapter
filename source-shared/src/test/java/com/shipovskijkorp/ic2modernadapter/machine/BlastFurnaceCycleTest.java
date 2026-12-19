package com.shipovskijkorp.ic2modernadapter.machine;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.charset.StandardCharsets;
import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

class BlastFurnaceCycleTest {
    @Test void heatsOnlyWithInputOrRedstoneAndCoolsIfHeatIsNotDrawn() {
        var cycle = new BlastFurnaceCycle();
        assertEquals(0, cycle.heatRequest(false, false));
        assertEquals(50_100, cycle.heatRequest(true, false));
        assertEquals(50_100, cycle.heatRequest(false, true));
        for (int tick = 0; tick < 2_500; tick++) cycle.updateHeat(cycle.heatRequest(false, true), 20);
        assertEquals(50_000, cycle.heat);
        assertTrue(cycle.hot());
        cycle.updateHeat(cycle.heatRequest(false, true), 6_000);
        assertEquals(50_100, cycle.heat);
        assertEquals(0, cycle.heatRequest(true, true));
        cycle.updateHeat(0, 0);
        assertEquals(50_099, cycle.heat);
        for (int tick = 0; tick < 100; tick++) cycle.updateHeat(cycle.heatRequest(true, false), 0);
        assertFalse(cycle.hot());
    }

    @Test void sixThousandPaidTicksCompleteExactlyOneChargeAfterStarvation() {
        var cycle = new BlastFurnaceCycle();
        cycle.restore(50_000, 1_000, 0, "test:iron");
        for (int tick = 0; tick < 1_000; tick++) assertFalse(cycle.advance("test:iron", 6_000, 1));
        assertEquals(1_000, cycle.progress);
        assertEquals(0, cycle.air);
        assertFalse(cycle.advance("test:iron", 6_000, 1));
        assertEquals(1_000, cycle.progress);
        cycle.air = 5_000;
        cycle.updateHeat(0, 0);
        assertFalse(cycle.advance("test:iron", 6_000, 1));
        assertEquals(5_000, cycle.air);
        cycle.updateHeat(cycle.heatRequest(true, false), 20);
        for (int tick = 0; tick < 4_999; tick++) assertFalse(cycle.advance("test:iron", 6_000, 1));
        assertEquals(1, cycle.air);
        assertTrue(cycle.advance("test:iron", 6_000, 1));
        assertEquals(0, cycle.progress);
        assertEquals(0, cycle.air);
        assertFalse(cycle.advance("test:iron", 6_000, 1));
    }

    @Test void blockedOutputAndRecipeSwapsDoNotCarryProgressForward() {
        var cycle = new BlastFurnaceCycle();
        cycle.restore(50_000, 15, 5_999, "test:iron");
        assertFalse(cycle.advance(null, 6_000, 1));
        assertEquals(0, cycle.progress);
        assertEquals(15, cycle.air);
        cycle.restore(50_000, 15, 5_999, "test:iron");
        assertFalse(cycle.advance("test:new_input", 6_000, 1));
        assertEquals(1, cycle.progress);
        assertEquals(14, cycle.air);
    }

    @Test void savesHeatAirAndProgressAndResumesWithoutFreeOutput() {
        var before = new BlastFurnaceCycle();
        before.restore(50_056, 423, 5_999, "test:iron");
        var save = new CompoundTag();
        before.save(save);
        var after = new BlastFurnaceCycle();
        after.load(save);
        assertEquals(50_056, after.heat);
        assertEquals(423, after.air);
        assertEquals(5_999, after.progress);
        assertEquals("test:iron", after.recipe);
        assertTrue(after.advance("test:iron", 6_000, 1));
        assertEquals(422, after.air);
    }

    @Test void importsPerTickAirAndDurationAsMetadataRatherThanProducts() {
        var recipe = LegacyMachineRecipeParser.parse(MachineSpec.BLAST_FURNACE, "example.ini",
                "minecraft:iron_ore = minecraft:iron_ingot minecraft:charcoal @fluid:3 @duration:20\n"
                        .getBytes(StandardCharsets.UTF_8)).get(0);
        assertEquals(3, recipe.fluidMb());
        assertEquals(20, recipe.durationTicks());
        assertEquals(2, recipe.outputs().size());
        assertTrue(recipe.input().contains("item:minecraft:deepslate_iron_ore"));
    }
}
