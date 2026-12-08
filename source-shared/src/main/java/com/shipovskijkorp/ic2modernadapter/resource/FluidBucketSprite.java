package com.shipovskijkorp.ic2modernadapter.resource;

import java.awt.image.BufferedImage;

/** Pixel operations for a runtime-generated Fabric bucket sprite. */
final class FluidBucketSprite {
    private FluidBucketSprite() {}

    /** The vanilla water and lava sprites differ exactly where the contents are visible.
     * Preserve the metal silhouette, replace only those pixels, and rotate buoyant gases.
     */
    static BufferedImage fill(BufferedImage empty, BufferedImage water, BufferedImage lava,
                              BufferedImage fluid, boolean invert) {
        int width = empty.getWidth(), height = empty.getHeight();
        int frame = Math.min(fluid.getWidth(), fluid.getHeight());
        BufferedImage result = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int waterPixel = water.getRGB(x, y), lavaPixel = lava.getRGB(x, y);
                int pixel = waterPixel;
                if (waterPixel != lavaPixel && ((waterPixel | lavaPixel) >>> 24) != 0) {
                    int content = fluid.getRGB(x * frame / width, y * frame / height);
                    // Render translucent contents over the actual empty container, never blue water.
                    pixel = over(content, empty.getRGB(x, y));
                }
                result.setRGB(invert ? width - 1 - x : x, invert ? height - 1 - y : y, pixel);
            }
        }
        return result;
    }

    private static int over(int front, int back) {
        int a = front >>> 24, b = back >>> 24;
        int background = b * (255 - a) / 255;
        int alpha = a + background;
        if (alpha == 0) return 0;
        int rgb = alpha << 24;
        for (int shift : new int[]{16, 8, 0}) {
            int c = (((front >>> shift) & 255) * a + ((back >>> shift) & 255) * background) / alpha;
            rgb |= c << shift;
        }
        return rgb;
    }
}
