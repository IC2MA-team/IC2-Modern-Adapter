package com.shipovskijkorp.ic2modernadapter.resource;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class JetpackArmorTextureTest {
    @Test void onlyRedPanelsAreRecolored() throws Exception {
        BufferedImage source = new BufferedImage(4, 2, BufferedImage.TYPE_INT_ARGB);
        int[] pixels = {0xffcf0000, 0xffe51212, 0x80e51212, 0xff777777, 0xffe5e5e5, 0x00000000, 0xff534738, 0xff111111};
        source.setRGB(0, 0, 4, 2, pixels, 0, 4);
        ByteArrayOutputStream png = new ByteArrayOutputStream();
        ImageIO.write(source, "png", png);
        BufferedImage result = ImageIO.read(new ByteArrayInputStream(JetpackArmorTexture.biogas(png.toByteArray())));
        assertEquals(4, result.getWidth());
        assertEquals(2, result.getHeight());
        assertNotEquals(pixels[0], result.getRGB(0, 0));
        assertNotEquals(pixels[1], result.getRGB(1, 0));
        assertNotEquals(result.getRGB(0, 0), result.getRGB(1, 0));
        assertEquals(0x80, result.getRGB(2, 0) >>> 24);
        for (int i = 3; i < pixels.length; i++) assertEquals(pixels[i], result.getRGB(i % 4, i / 4));
    }
}
