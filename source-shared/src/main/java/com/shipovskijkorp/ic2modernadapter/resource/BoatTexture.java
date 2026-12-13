package com.shipovskijkorp.ic2modernadapter.resource;

import java.awt.image.BufferedImage;
import java.io.IOException;

/** Converts the supplied original boat atlas to the modern native boat model, without bundled original art. */
public final class BoatTexture {
    public static byte[] convert(byte[] bytes) throws IOException {
        BufferedImage source=MemoryPngCodec.decode(bytes);
        if(source==null || source.getWidth()<64 || source.getHeight()<32) throw new IOException("Invalid original boat texture");
        BufferedImage result=new BufferedImage(128,64,BufferedImage.TYPE_INT_ARGB);
        if(source.getWidth()>=128 && source.getHeight()>=64) {
            for(int y=0;y<64;y++) for(int x=0;x<128;x++) result.setRGB(x,y,source.getRGB(x*source.getWidth()/128,y*source.getHeight()/64));
        } else {
            // Legacy 64x32 atlas: separate long/short hull panels and floor.
            panel(source,result,4,12,48,20,0,0,62,19,64,32,false);
            panel(source,result,2,2,40,5,0,19,40,8,64,32,false);
            panel(source,result,2,2,40,5,0,27,40,8,64,32,true);
            panel(source,result,2,2,40,5,0,35,62,8,64,32,false);
            panel(source,result,2,2,40,5,0,43,62,8,64,32,true);
        }
        // Modern boats have separate paddle UV islands. Derive their finish from the original hull.
        int w=source.getWidth()>=128?128:64,h=w/2;
        panel(source,result,2,w==128?37:2,w==128?54:40,5,62,0,42,20,w,h,false);
        panel(source,result,2,w==128?37:2,w==128?54:40,5,62,20,42,20,w,h,false);
        return MemoryPngCodec.encode(result);
    }
    private static void panel(BufferedImage src,BufferedImage dst,int sx,int sy,int sw,int sh,int dx,int dy,int dw,int dh,int referenceW,int referenceH,boolean mirror) {
        int fallback=0xFF707070;
        for(int y=0;y<sh;y++) for(int x=0;x<sw;x++) {
            int c=src.getRGB((sx+x)*src.getWidth()/referenceW,(sy+y)*src.getHeight()/referenceH);
            if((c>>>24)==255) fallback=c;
        }
        for(int y=0;y<dh;y++) for(int x=0;x<dw;x++) {
            int px=mirror?dw-1-x:x;
            int c=src.getRGB((sx+px*sw/dw)*src.getWidth()/referenceW,(sy+y*sh/dh)*src.getHeight()/referenceH);
            dst.setRGB(dx+x,dy+y,(c>>>24)==0?fallback:c|0xFF000000);
        }
    }
    private BoatTexture() {}
}
