package com.shipovskijkorp.ic2modernadapter.resource;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import javax.imageio.ImageIO;

/** Derives a separate worn biogas texture from the user's original IC2 armor texture. */
final class JetpackArmorTexture {
    private JetpackArmorTexture() {}

    static byte[] biogas(byte[] original) throws IOException {
        BufferedImage source = ImageIO.read(new ByteArrayInputStream(original));
        if (source == null) throw new IOException("Invalid original jetpack armor texture");
        BufferedImage result = new BufferedImage(source.getWidth(), source.getHeight(), BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < source.getHeight(); y++) {
            for (int x = 0; x < source.getWidth(); x++) {
                result.setRGB(x, y, biogasPixel(source.getRGB(x, y)));
            }
        }
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        if (!ImageIO.write(result, "png", png)) throw new IOException("Cannot encode biogas jetpack texture");
        return png.toByteArray();
    }

    static int biogasPixel(int argb) {
        int alpha = argb >>> 24;
        int red = (argb >>> 16) & 255, green = (argb >>> 8) & 255, blue = argb & 255;
        // Only the red cells change. Keep geometry, metal shading, straps and alpha intact.
        if (alpha == 0 || red < 100 || red - green < 70 || red - blue < 70) return argb;
        // Yellow-green palette of the original biogas inventory sprite, with the original shading.
        float light = Math.max(0F, Math.min(1F, (red - 207F) / 22F));
        int r = Math.round(232 + 7 * light);
        int g = Math.round(244 + 4 * light);
        int b = Math.round(108 + 44 * light);
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }
}
