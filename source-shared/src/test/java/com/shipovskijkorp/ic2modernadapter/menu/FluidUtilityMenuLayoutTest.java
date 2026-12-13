package com.shipovskijkorp.ic2modernadapter.menu;

import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import java.util.List;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FluidUtilityMenuLayoutTest {
    @Test void pumpUsesOriginalDynamicGuiCoordinates() {
        assertEquals(166, PowerUnitMenu.screenHeight(PowerUnitSpec.PUMP));
        assertEquals(84, PowerUnitMenu.inventoryY(PowerUnitSpec.PUMP));
        assertEquals(List.of(new PowerUnitMenu.Position(0,99,17), new PowerUnitMenu.Position(1,132,34),
                new PowerUnitMenu.Position(2,8,44), new PowerUnitMenu.Position(3,152,8),
                new PowerUnitMenu.Position(4,152,26), new PowerUnitMenu.Position(5,152,44),
                new PowerUnitMenu.Position(6,152,62)), PowerUnitMenu.positions(PowerUnitSpec.PUMP));
    }
    @Test void distillerUsesOriginalFixedTextureAndVisibleSlots() {
        assertEquals(184, PowerUnitMenu.screenHeight(PowerUnitSpec.SOLAR_DISTILLER));
        assertEquals(102, PowerUnitMenu.inventoryY(PowerUnitSpec.SOLAR_DISTILLER));
        assertEquals(List.of(new PowerUnitMenu.Position(0,17,27), new PowerUnitMenu.Position(1,17,45),
                new PowerUnitMenu.Position(2,136,64), new PowerUnitMenu.Position(3,136,82),
                new PowerUnitMenu.Position(4,152,8), new PowerUnitMenu.Position(5,152,26)),
                PowerUnitMenu.positions(PowerUnitSpec.SOLAR_DISTILLER));
    }
}
