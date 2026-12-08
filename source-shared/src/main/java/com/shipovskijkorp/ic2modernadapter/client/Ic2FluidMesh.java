package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.fluid.Ic2WorldFluid;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.Vec3;

/** Fluid surface tessellation. Coordinates and winding are reflected for buoyant fluids. */
public final class Ic2FluidMesh {
    private static final float EPS = 0.001f;
    private Ic2FluidMesh() {}
    @FunctionalInterface public interface Sink {
        void vertex(float x, float y, float z, float u, float v, float shade, int light, float nx, float ny, float nz);
    }
    public static void render(BlockAndTintGetter world, BlockPos pos, FluidState state,
                              TextureAtlasSprite still, TextureAtlasSprite flow, Sink sink) {
        if (!(state.getType() instanceof Ic2WorldFluid fluid)) return;
        boolean inverted = fluid.spec().rises();
        Direction surface = inverted ? Direction.DOWN : Direction.UP;
        Direction base = surface.getOpposite();
        float[] h = {corner(world,pos,fluid,-1,-1), corner(world,pos,fluid,-1,1),
                     corner(world,pos,fluid,1,1), corner(world,pos,fluid,1,-1)};
        int light = maxLight(LevelRenderer.getLightColor(world,pos), LevelRenderer.getLightColor(world,pos.relative(surface)));
        float x = pos.getX() & 15, y = pos.getY() & 15, z = pos.getZ() & 15;
        if (!same(world,pos.relative(surface),fluid)) {
            Vec3 vector = state.getFlow(world,pos);
            boolean moving = Math.abs(vector.x) + Math.abs(vector.z) > 1e-6;
            float[] u = {0,0,1,1}, v = {0,1,1,0};
            TextureAtlasSprite sprite = moving ? flow : still;
            if (moving) {
                // The flowing texture is a 2x2 tile; use its middle quarter rotated into the current.
                double angle = Math.atan2(vector.z, vector.x) - Math.PI / 2;
                double cos = Math.cos(angle), sin = Math.sin(angle);
                for (int i=0;i<4;i++) {
                    double a = u[i] - .5, b = v[i] - .5;
                    u[i] = (float)(.5 + .5*(a*cos-b*sin));
                    v[i] = (float)(.5 + .5*(a*sin+b*cos));
                }
            }
            quad(sink,sprite,x,y,z,inverted,new float[][]{{0,h[0]-EPS,0},{0,h[1]-EPS,1},{1,h[2]-EPS,1},{1,h[3]-EPS,0}},u,v,1,light,0,1,0,true);
        }
        if (visible(world,pos,base,fluid)) {
            quad(sink,still,x,y,z,inverted,new float[][]{{0,EPS,1},{0,EPS,0},{1,EPS,0},{1,EPS,1}},
                    new float[]{0,0,1,1},new float[]{1,0,0,1},world.getShade(base,true),light,0,-1,0,false);
        }
        side(world,pos,fluid,sink,flow,x,y,z,inverted,Direction.WEST,0,0,0,1,h[0],h[1],light);
        side(world,pos,fluid,sink,flow,x,y,z,inverted,Direction.SOUTH,0,1,1,1,h[1],h[2],light);
        side(world,pos,fluid,sink,flow,x,y,z,inverted,Direction.EAST,1,1,1,0,h[2],h[3],light);
        side(world,pos,fluid,sink,flow,x,y,z,inverted,Direction.NORTH,1,0,0,0,h[3],h[0],light);
    }
    private static int maxLight(int a,int b) { return Math.max(a & 65535,b & 65535) | (Math.max(a >>> 16,b >>> 16) << 16); }
    private static boolean same(BlockAndTintGetter world, BlockPos pos, Ic2WorldFluid fluid) { return fluid.isSame(world.getFluidState(pos).getType()); }
    private static boolean visible(BlockAndTintGetter world,BlockPos pos,Direction face,Ic2WorldFluid fluid) {
        BlockPos neighbor=pos.relative(face);
        return !same(world,neighbor,fluid) && !world.getBlockState(neighbor).isFaceSturdy(world,neighbor,face.getOpposite());
    }
    private static float corner(BlockAndTintGetter world, BlockPos pos, Ic2WorldFluid fluid, int dx, int dz) {
        float sum=0; int weight=0;
        Direction opposite=fluid.gravity().getOpposite();
        for (int i=0;i<2;i++) for (int j=0;j<2;j++) {
            BlockPos sample=pos.offset(i*dx,0,j*dz);
            FluidState neighbor=world.getFluidState(sample);
            if (fluid.isSame(neighbor.getType())) {
                if (!world.getFluidState(sample.relative(opposite)).isEmpty()) return 1;
                int w=neighbor.isSource()?11:1;
                sum+=neighbor.getAmount()/9f*w; weight+=w;
            } else if (!world.getBlockState(sample).blocksMotion()) {
                if (same(world,sample.relative(opposite),fluid)) return 1;
                if (!neighbor.isEmpty()) sum+=neighbor.getOwnHeight();
                weight++;
            }
        }
        return weight==0?0:sum/weight;
    }
    private static void side(BlockAndTintGetter world,BlockPos pos,Ic2WorldFluid fluid,Sink sink,TextureAtlasSprite flow,
                             float x,float y,float z,boolean inverted,Direction face,float ax,float az,float bx,float bz,float ha,float hb,int light) {
        if (!visible(world,pos,face,fluid)) return;
        float ox=-face.getStepX()*EPS, oz=-face.getStepZ()*EPS;
        quad(sink,flow,x,y,z,inverted,new float[][]{{ax+ox,ha,az+oz},{ax+ox,EPS,az+oz},{bx+ox,EPS,bz+oz},{bx+ox,hb,bz+oz}},
                new float[]{0,0,.5f,.5f},new float[]{(1-ha)*.5f,.5f,.5f,(1-hb)*.5f},world.getShade(face,true),light,face.getStepX(),0,face.getStepZ(),true);
    }
    private static void quad(Sink sink,TextureAtlasSprite sprite,float x,float y,float z,boolean invert,float[][] vertices,float[] u,float[] v,
                             float shade,int light,float nx,float ny,float nz,boolean doubleSided) {
        for(int pass=0;pass<(doubleSided?2:1);pass++) {
            boolean reverse=invert^(pass==1); float sign=pass==1?-1:1;
            for(int j=0;j<4;j++) {
                int i=reverse?3-j:j; float[] p=vertices[i];
                sink.vertex(x+p[0],y+(invert?1-p[1]:p[1]),z+p[2],
                        sprite.getU0()+(sprite.getU1()-sprite.getU0())*u[i],sprite.getV0()+(sprite.getV1()-sprite.getV0())*v[i],
                        shade,light,nx*sign,ny*(invert?-1:1)*sign,nz*sign);
            }
        }
    }
}
