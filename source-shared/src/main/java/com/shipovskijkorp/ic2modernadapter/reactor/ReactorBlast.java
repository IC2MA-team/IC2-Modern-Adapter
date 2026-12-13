package com.shipovskijkorp.ic2modernadapter.reactor;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Standalone game-world ray simulation. World coordinates are relative to the reactor block. */
public final class ReactorBlast {
    public static final float LIMIT = 45F;
    public static final float AIR = -.5F, STOP = Float.NEGATIVE_INFINITY;
    private static final float DROP_THRESHOLD = 8F;
    @FunctionalInterface public interface Medium {
        /** Positive cost: destructible block; negative cost: transparent; STOP: ray ends. */
        float cost(int x, int y, int z);
    }
    public record Hit(int x, int y, int z, boolean mayDrop) {}
    public static final class Target {
        private final double x,y,z,distance;
        private double damage, push;
        public Target(double x,double y,double z) {
            this(x,y,z,.5,.5,.5);
        }
        public Target(double x,double y,double z,double originX,double originY,double originZ) {
            this.x=x; this.y=y; this.z=z;
            distance=Math.sqrt(square(x-originX)+square(y-originY)+square(z-originZ));
        }
        public double damage() { return damage; }
        public double push() { return Math.min(60,push); }
    }
    private final Medium medium;
    private final Random random;
    private final float power;
    private final double originX, originY, originZ;
    private final int radius, width;
    private final float[][] costs;
    private final byte[][] hits;
    private final List<Target> targets;
    public ReactorBlast(float power, long seed, Medium medium, List<Target> targets) {
        this(power,seed,medium,targets,.5,.5,.5);
    }
    public ReactorBlast(float power, long seed, Medium medium, List<Target> targets, double originX, double originY, double originZ) {
        this(power,seed,medium,targets,originX,originY,originZ,LIMIT);
    }
    public ReactorBlast(float power,long seed,Medium medium,List<Target> targets,double originX,double originY,double originZ,float limit) {
        this.originX=originX; this.originY=originY; this.originZ=originZ;
        this.power=Float.isFinite(power) ? Math.max(0,Math.min(limit,power)) : 0;
        radius=(int)Math.ceil(this.power/.4)+1;
        width=2*radius+1;
        costs=new float[width][]; hits=new byte[width][];
        this.medium=medium; random=new Random(seed);
        this.targets=new ArrayList<>(targets);
        this.targets.sort(Comparator.comparingDouble(t -> t.distance));
    }
    public static int range(float power) { return range(power,LIMIT); }
    public static int range(float power,float limit) { return (int)Math.ceil(Math.max(0,Math.min(limit,power))/.4); }
    /** The special water rule belongs to heat and nuclear blasts, not to the igniter. */
    public static boolean usesSpecialWaterAbsorption(boolean heat, boolean reactor, int radiation) {
        return heat || reactor || radiation > 0;
    }
    public static float materialCost(float resistance) {
        if (resistance < 0 || !Float.isFinite(resistance)) return STOP;
        float cost=.5F+.3F*(resistance+4F);
        // Legacy exceptionally resistant blocks are left intact without absorbing the entire ray.
        return cost>1000F ? AIR : cost;
    }
    public List<Hit> trace() {
        if (power<=0) return List.of();
        int n=(int)Math.ceil(Math.PI/Math.atan(1.0/(power/.4)));
        double[] sinAz=new double[n], cosAz=new double[n];
        for (int i=0;i<n;i++) { double a=2*Math.PI*i/n; sinAz[i]=Math.sin(a); cosAz[i]=Math.cos(a); }
        for (int j=0;j<n;j++) {
            double p=Math.PI*j/n, sp=Math.sin(p), cp=Math.cos(p);
            for (int i=0;i<2*n;i++)
                ray(originX,originY,originZ,sp*cosAz[i%n],cp,sp*sinAz[i%n],power,
                        !targets.isEmpty() && i%8==0 && j%8==0);
        }
        var result=new ArrayList<Hit>();
        for(int y=0;y<width;y++) if(hits[y]!=null) {
            for(int i=0;i<hits[y].length;i++) if(hits[y][i]!=0)
                result.add(new Hit(i%width-radius,y-radius,i/width-radius,hits[y][i]==1));
        }
        return result;
    }
    private void ray(double x,double y,double z,double dx,double dy,double dz,double energy,boolean sampleEntities) {
        for(int step=0;energy>=.5;step++,x+=dx,y+=dy,z+=dz) {
            int bx=(int)Math.floor(x)+radius, by=(int)Math.floor(y)+radius, bz=(int)Math.floor(z)+radius;
            if(bx<0||by<0||bz<0||bx>=width||by>=width||bz>=width) return;
            int i=bz*width+bx;
            float[] layer=costs[by];
            if(layer==null) costs[by]=layer=new float[width*width];
            float cost=layer[i];
            if(cost==0) {
                cost=medium.cost(bx-radius,by-radius,bz-radius);
                if(cost==0 || Float.isNaN(cost)) cost=STOP;
                layer[i]=cost;
            }
            double loss=Math.abs(cost);
            if(loss>energy) return;
            if(cost>0) {
                byte[] marked=hits[by];
                if(marked==null) hits[by]=marked=new byte[width*width];
                marked[i]=(byte)Math.max(marked[i],energy>DROP_THRESHOLD ? 2 : 1);
            }
            if(sampleEntities && step%8==4) sample(x,y,z,step,energy);
            if(loss>10) for(int k=0;k<5;k++) {
                double az=random.nextDouble()*2*Math.PI, el=random.nextDouble()*Math.PI;
                double s=Math.sin(el);
                ray(x,y,z,s*Math.cos(az),Math.cos(el),s*Math.sin(az),loss*.4,false);
            }
            energy-=loss;
        }
    }
    private void sample(double x,double y,double z,int step,double energy) {
        double min=Math.max(0,step-5),max=step+5;
        int lo=0,hi=targets.size();
        while(lo<hi) { int m=(lo+hi)>>>1; if(targets.get(m).distance<min) lo=m+1; else hi=m; }
        for(int i=lo;i<targets.size();i++) {
            Target t=targets.get(i); if(t.distance>=max) break;
            if(square(t.x-x)+square(t.y-y)+square(t.z-z)<=25) {
                t.damage+=4*energy; t.push+=.0875*energy;
            }
        }
    }
    private static double square(double a) { return a*a; }
}
