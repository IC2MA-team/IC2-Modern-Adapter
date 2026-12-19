package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HeatGeneratorMenuLayoutTest {
    @Test void fluidHeatGeneratorUsesFixedOriginalContainerCoordinates() {
        assertEquals(166, PowerUnitMenu.screenHeight(PowerUnitSpec.FLUID_HEAT));
        assertEquals(84, PowerUnitMenu.inventoryY(PowerUnitSpec.FLUID_HEAT));
        assertEquals(List.of(new PowerUnitMenu.Position(0,27,21),
                new PowerUnitMenu.Position(1,27,54)), PowerUnitMenu.positions(PowerUnitSpec.FLUID_HEAT));
    }

    @Test void solidHeatGeneratorUsesOriginalFuelAndAshSlots() {
        assertEquals(166, PowerUnitMenu.screenHeight(PowerUnitSpec.SOLID_HEAT));
        assertEquals(84, PowerUnitMenu.inventoryY(PowerUnitSpec.SOLID_HEAT));
        assertEquals(List.of(new PowerUnitMenu.Position(0,81,46),
                new PowerUnitMenu.Position(1,114,46)), PowerUnitMenu.positions(PowerUnitSpec.SOLID_HEAT));
    }

    @Test void radioisotopeHeatGeneratorCentersSixPelletSlotsAboveTheReadout() {
        assertEquals(166, PowerUnitMenu.screenHeight(PowerUnitSpec.RT_HEAT));
        assertEquals(84, PowerUnitMenu.inventoryY(PowerUnitSpec.RT_HEAT));
        List<PowerUnitMenu.Position> positions = new ArrayList<>();
        for (int i=0;i<6;i++) positions.add(new PowerUnitMenu.Position(i,62+i%3*18,27+i/3*18));
        assertEquals(positions, PowerUnitMenu.positions(PowerUnitSpec.RT_HEAT));
    }

    @Test void electricHeatGeneratorKeepsTenCoilsAndSeparateBatterySlot() {
        assertEquals(166, PowerUnitMenu.screenHeight(PowerUnitSpec.ELECTRIC_HEAT));
        assertEquals(84, PowerUnitMenu.inventoryY(PowerUnitSpec.ELECTRIC_HEAT));
        List<PowerUnitMenu.Position> positions = new ArrayList<>();
        positions.add(new PowerUnitMenu.Position(0,8,62));
        for (int i=0;i<10;i++) positions.add(new PowerUnitMenu.Position(i+1,44+i%5*18,27+i/5*18));
        assertEquals(positions, PowerUnitMenu.positions(PowerUnitSpec.ELECTRIC_HEAT));
    }

    @Test void liquidExchangerAlignsItsTanksConductorsAndUpgradeSlots() {
        var spec = PowerUnitSpec.LIQUID_EXCHANGER;
        assertEquals(204, PowerUnitMenu.screenHeight(spec));
        assertEquals(122, PowerUnitMenu.inventoryY(spec));
        List<PowerUnitMenu.Position> positions = new ArrayList<>(List.of(
                new PowerUnitMenu.Position(0,8,103), new PowerUnitMenu.Position(1,26,103),
                new PowerUnitMenu.Position(2,134,103), new PowerUnitMenu.Position(3,152,103)));
        for (int i = 0; i < 3; i++) positions.add(new PowerUnitMenu.Position(4+i,62+i*18,103));
        for (int i = 0; i < 10; i++) positions.add(new PowerUnitMenu.Position(7+i,46+i%5*17,50+i/5*22));
        assertEquals(positions, PowerUnitMenu.positions(spec));
    }

    @Test void stirlingElectricGeneratorHasOnlyPlayerInventory() {
        assertEquals(166, PowerUnitMenu.screenHeight(PowerUnitSpec.STIRLING_EU));
        assertEquals(84, PowerUnitMenu.inventoryY(PowerUnitSpec.STIRLING_EU));
        assertTrue(PowerUnitMenu.positions(PowerUnitSpec.STIRLING_EU).isEmpty());
        assertEquals(0, PowerUnitSpec.STIRLING_EU.slots);
    }

    @Test void stirlingKineticGeneratorRetainsItsDistinct204PixelGui() {
        assertEquals(204, PowerUnitMenu.screenHeight(PowerUnitSpec.STIRLING_KU));
        assertEquals(122, PowerUnitMenu.inventoryY(PowerUnitSpec.STIRLING_KU));
        assertEquals(List.of(new PowerUnitMenu.Position(0,8,103),new PowerUnitMenu.Position(1,26,103),
                new PowerUnitMenu.Position(2,134,103),new PowerUnitMenu.Position(3,152,103),
                new PowerUnitMenu.Position(4,62,103),new PowerUnitMenu.Position(5,80,103),
                new PowerUnitMenu.Position(6,98,103)),PowerUnitMenu.positions(PowerUnitSpec.STIRLING_KU));
    }
}
