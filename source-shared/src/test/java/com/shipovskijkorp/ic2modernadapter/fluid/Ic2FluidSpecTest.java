package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.content.OriginalContentManifest;
import java.util.Set;
import java.util.stream.Collectors;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Ic2FluidSpecTest {
    @Test void matchesOriginalRegistry() {
        assertEquals(18, Ic2FluidSpec.values().length);
        assertEquals(Set.copyOf(OriginalContentManifest.get().registries().fluidPaths()), Set.copyOf(Ic2FluidSpec.paths()));
    }
    @Test void densityNotGasFlagDeterminesDirection() {
        assertEquals(Set.of("steam", "superheated_steam", "air", "hydrogen", "oxygen"),
            java.util.Arrays.stream(Ic2FluidSpec.values()).filter(Ic2FluidSpec::rises).map(Ic2FluidSpec::path).collect(Collectors.toSet()));
        assertTrue(Ic2FluidSpec.BIOGAS.gaseous);
        assertFalse(Ic2FluidSpec.BIOGAS.rises());
        assertEquals(1250, Ic2FluidSpec.PAHOEHOE_LAVA.tickDelay());
        assertEquals(1, Ic2FluidSpec.SUPERHEATED_STEAM.tickDelay());
        assertEquals(Ic2FluidSpec.STEAM.stillTexture(), Ic2FluidSpec.STEAM.flowTexture());
        assertNotEquals(Ic2FluidSpec.COOLANT.stillTexture(), Ic2FluidSpec.COOLANT.flowTexture());
    }
    @Test void originalMaterialDeterminesEntityImmersion() {
        assertEquals(Set.of("steam", "superheated_steam", "air", "hydrogen", "oxygen"),
            java.util.Arrays.stream(Ic2FluidSpec.values()).filter(spec -> !spec.waterLike())
                .map(Ic2FluidSpec::path).collect(Collectors.toSet()));
        assertTrue(Ic2FluidSpec.BIOGAS.waterLike());
        assertTrue(Ic2FluidSpec.BIOGAS.gaseous);
        assertFalse(Ic2FluidSpec.BIOGAS.rises());
    }
}
