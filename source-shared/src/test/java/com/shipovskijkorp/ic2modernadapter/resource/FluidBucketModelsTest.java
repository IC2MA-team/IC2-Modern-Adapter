package com.shipovskijkorp.ic2modernadapter.resource;

import java.awt.image.BufferedImage;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FluidBucketModelsTest {
    @Test
    void preservesMetalAndReplacesOnlyTheFillAndInvertsGas() {
        BufferedImage empty = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        BufferedImage water = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        BufferedImage lava = new BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB);
        BufferedImage fluid = new BufferedImage(4, 8, BufferedImage.TYPE_INT_ARGB);
        for (BufferedImage bucket : new BufferedImage[]{empty, water, lava}) bucket.setRGB(1, 2, 0xFFAAAAAA);
        empty.setRGB(1, 1, 0xFF222222);
        water.setRGB(1, 1, 0xFF2244FF);
        lava.setRGB(1, 1, 0xFFFF4400);
        fluid.setRGB(1, 1, 0xFF44CC22);
        fluid.setRGB(1, 5, 0xFFFF0000); // A later animation frame must not leak into the icon.
        BufferedImage normal = FluidBucketSprite.fill(empty, water, lava, fluid, false);
        assertEquals(0xFF44CC22, normal.getRGB(1, 1));
        assertEquals(0xFFAAAAAA, normal.getRGB(1, 2));
        assertEquals(0, normal.getRGB(0, 0));
        BufferedImage gas = FluidBucketSprite.fill(empty, water, lava, fluid, true);
        assertEquals(0xFF44CC22, gas.getRGB(2, 2));
        assertEquals(0xFFAAAAAA, gas.getRGB(2, 1));
    }
}
