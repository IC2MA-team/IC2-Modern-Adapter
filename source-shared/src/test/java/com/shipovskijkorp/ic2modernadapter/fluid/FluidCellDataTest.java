package com.shipovskijkorp.ic2modernadapter.fluid;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class FluidCellDataTest {
    @Test
    void readsOriginalIc2FluidRegistryNames() {
        assertEquals(ResourceLocation.tryParse("ic2ma:coolant"), FluidCellData.legacyFluidId("ic2coolant"));
    }

    @Test
    void readsVanillaAndNamespacedModFluidNames() {
        assertEquals(ResourceLocation.tryParse("minecraft:water"), FluidCellData.legacyFluidId("water"));
        assertEquals(ResourceLocation.tryParse("minecraft:lava"),
                FluidCellData.legacyFluidId("minecraft:lava"));
        assertEquals(ResourceLocation.tryParse("example:oil"),
                FluidCellData.legacyFluidId("example:oil"));
    }

    @Test
    void blankNameHasNoRegistryIdentity() {
        assertNull(FluidCellData.legacyFluidId(""));
    }
}
