package com.shipovskijkorp.ic2modernadapter.crop;

import java.util.List;
import java.util.random.RandomGenerator;

/** Persisted G/G/R genetics and breeding independent of the Minecraft world. */
public record CropGenome(int growth, int gain, int resistance) {
    public static final CropGenome BASE = new CropGenome(1,1,1);
    public CropGenome { growth=clamp(growth); gain=clamp(gain); resistance=clamp(resistance); }
    private static int clamp(int n) { return Math.max(0, Math.min(31,n)); }
    public static CropGenome inherit(CropGenome a,CropGenome b,RandomGenerator random){return inherit(List.of(a,b),random);}
    public static CropGenome inherit(List<CropGenome> parents,RandomGenerator random){
        int n=parents.size();if(n<2)throw new IllegalArgumentException("Need at least two parents");
        int g=0,y=0,r=0;for(var p:parents){g+=p.growth;y+=p.gain;r+=p.resistance;}
        return new CropGenome(g/n+random.nextInt(-n,n+1),y/n+random.nextInt(-n,n+1),r/n+random.nextInt(-n,n+1));
    }
    public int growthPoints(int light,int humidity,int nutrients,int air) {
        return light<5?0:Math.max(0,((6+growth)*(100+5*(humidity+nutrients+air)-growth-gain-resistance))/100);
    }
    public int growthPoints(CropKind crop,int humidity,int nutrients,int air,RandomGenerator random){
        int demand=Math.max(0,4*(crop.tier-1)+growth+gain+resistance);
        int supply=5*(humidity+nutrients+air);
        int delta=supply-demand;
        if(delta<-25 && random.nextInt(32)<=resistance)return -1;
        return Math.max(0,(3+growth+random.nextInt(7))*(100+(delta>=0?delta:delta*4))/100);
    }
    public int yield(RandomGenerator rng,CropKind kind) {
        double expected=Math.pow(.95,kind.tier)*Math.pow(1.03,gain);
        if(kind.isMetal()&&kind.tier==6)expected/=2;
        return (int)Math.max(0,Math.round(expected*(1+.6827*rng.nextGaussian())));
    }
    public int seedCount(RandomGenerator rng,CropKind kind,int age,boolean mature){
        if(age<2)return 0;
        double chance=(age==2?.25:.5)*Math.pow(.8,kind.tier);
        double resistanceBonus=chance*Math.pow(1.1,resistance);
        if(!mature)return rng.nextDouble()<resistanceBonus*1.5?1:0;
        int n=rng.nextDouble()<(resistanceBonus+1)*.8?1:0;
        if(rng.nextDouble()<(chance+growth/100.0)*Math.pow(.95,Math.max(0,gain-23)))n++;
        return n;
    }
    public static CropKind breed(CropKind a,CropKind b,RandomGenerator rng){return breed(List.of(a,b),rng);}
    public static CropKind breed(List<CropKind> parents,RandomGenerator rng){
        if(parents.size()<2)throw new IllegalArgumentException("Need at least two parents");
        var candidates=CropKind.cultivars();
        int[] weights=new int[candidates.size()];int total=0;
        for(int i=0;i<weights.length;i++){
            for(CropKind p:parents)weights[i]+=weight(candidates.get(i),p);
            total+=weights[i];
        }
        if(total<=0)return parents.get(0);
        int roll=rng.nextInt(total);
        for(int i=0;i<weights.length;i++){roll-=weights[i];if(roll<0)return candidates.get(i);}
        return parents.get(0);
    }
    private static int weight(CropKind candidate,CropKind parent){
        if(candidate==parent)return 500;
        int score=CropTraits.of(candidate).similarity(CropTraits.of(parent));
        int difference=candidate.tier-parent.tier;
        if(difference>1)score-=2*difference;
        else if(difference<-3)score+=difference;
        return Math.max(0,score);
    }
}
