package com.shipovskijkorp.ic2modernadapter.content.block;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static net.minecraft.core.Direction.*;
import static org.junit.jupiter.api.Assertions.*;

class MachineFacingRulesTest {
    @Test void playerLookTakesPrecedenceOverPlacementFace() {
        Vec3 lookingNorthAndDown = new Vec3(0, -0.9, -0.2);
        for (Direction clicked : Direction.values()) {
            assertEquals(UP, MachineFacingRules.forPath("solid_heat_generator").placement(lookingNorthAndDown, clicked));
            assertEquals(SOUTH, MachineFacingRules.forPath("induction_furnace").placement(lookingNorthAndDown, clicked));
            assertEquals(SOUTH, MachineFacingRules.forPath("teleporter").placement(lookingNorthAndDown, clicked));
        }
    }

    @Test void restrictedMachinesChooseTheClosestValidFacingRatherThanFlipping() {
        var pad = MachineFacingRules.forPath("chargepad_mfsu");
        assertEquals(SOUTH, pad.placement(new Vec3(0, -0.9, -0.3), EAST));
        assertEquals(DOWN, pad.placement(new Vec3(0, 0.9, -0.3), EAST));
        assertEquals(DOWN, MachineFacingRules.forPath("chunk_loader").placement(null, UP));
        assertEquals(DOWN, MachineFacingRules.forPath("chunk_loader").placement(null, DOWN));
        assertFalse(pad.supportsWrench(UP));
        assertTrue(pad.supportsWrench(DOWN));
    }

    @Test void fixedAndAttachedMachinesHaveSeparatePolicies() {
        Vec3 look = new Vec3(.8, .1, .2);
        assertEquals(NORTH, MachineFacingRules.forPath("reactor_fluid_port").placement(look, SOUTH));
        assertEquals(DOWN, MachineFacingRules.forPath("wooden_storage_box").placement(look, SOUTH));
        assertEquals(DOWN, MachineFacingRules.forPath("creative_generator").placement(look, SOUTH));
        assertEquals(EAST, MachineFacingRules.forPath("luminator").placement(look, EAST));
        assertEquals(UP, MachineFacingRules.forPath("luminator").placement(look, UP));
        assertEquals(WEST, MachineFacingRules.forPath("mfsu").placement(null, EAST));
        assertEquals(NORTH, MachineFacingRules.forPath("macerator").placement(null, UP));
        assertEquals(DOWN, MachineFacingRules.forPath("batbox").placement(null, null));
    }

    @Test void placementAndWrenchRestrictionsMatchTheMachineFamily() {
        for (String id : new String[] {"mfsu", "lv_transformer", "pump", "blast_furnace",
                "solid_heat_generator", "fluid_heat_generator", "stirling_generator"}) {
            assertTrue(MachineFacingRules.forPath(id).supportsWrench(UP), id);
            assertTrue(MachineFacingRules.forPath(id).supportsWrench(DOWN), id);
        }
        for (String id : new String[] {"nuclear_reactor", "steam_generator", "solar_distiller",
                "teleporter", "electric_furnace", "tank"}) {
            assertFalse(MachineFacingRules.forPath(id).supportsWrench(UP), id);
            assertTrue(MachineFacingRules.forPath(id).supportsWrench(NORTH), id);
        }
        var portableTank = MachineFacingRules.forPath("bronze_tank");
        assertTrue(portableTank.supports(NORTH));
        assertFalse(portableTank.supportsWrench(NORTH));
        var ironFurnace = MachineFacingRules.forPath("iron_furnace");
        assertTrue(ironFurnace.supports(WEST));
        assertFalse(ironFurnace.supportsWrench(WEST));
    }

    @Test void alternateWrenchRotatesAroundTheSignedFaceAxis() {
        assertEquals(EAST, MachineFacingRules.wrenchFacing(NORTH, EAST, false, false));
        assertEquals(WEST, MachineFacingRules.wrenchFacing(NORTH, EAST, true, false));
        assertEquals(EAST, MachineFacingRules.wrenchFacing(NORTH, UP, false, true));
        assertEquals(WEST, MachineFacingRules.wrenchFacing(NORTH, UP, true, true));
        assertEquals(WEST, MachineFacingRules.wrenchFacing(NORTH, DOWN, false, true));
        assertEquals(EAST, MachineFacingRules.wrenchFacing(NORTH, DOWN, true, true));
        assertEquals(DOWN, MachineFacingRules.wrenchFacing(NORTH, EAST, false, true));
        assertEquals(DOWN, MachineFacingRules.wrenchFacing(EAST, SOUTH, false, true));
        assertEquals(UP, MachineFacingRules.wrenchFacing(UP, DOWN, false, true));
    }
}
