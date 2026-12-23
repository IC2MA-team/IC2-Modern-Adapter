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
    public int growthPoints(CropKind crop,int humidity,int nutrients,int air,RandomGenerator random){
        int demand=Math.max(0,4*(crop.tier-1)+growth+gain+resistance);
        int base=3+growth+random.nextInt(7);
        int supply=5*crop.environmentWeight(humidity,nutrients,air);
        int delta=supply-demand;
        if(delta<-25 && random.nextInt(32)>resistance)return -1;
        return Math.max(0,base*(100+(delta>=0?delta:delta*4))/100);
    }
    public int yield(RandomGenerator rng,CropKind kind) {
        double expected=kind.gainChance()*Math.pow(1.03,gain);
        return (int)Math.max(0,Math.round(expected*(1+.6827*rng.nextGaussian())));
    }
    public int parentChance(){return 4+(growth>=16?1:0)+(growth>=30?1:0)-Math.max(0,resistance-27);}
    public int extraGain(RandomGenerator rng){return rng.nextInt(100)<=gain?1:0;}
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
    public static CropKind breed(List<CropKind> parents,RandomGenerator rng){return breed(parents,rng,c->true);}
    public static CropKind breed(List<CropKind> parents,RandomGenerator rng,java.util.function.Predicate<CropKind> eligible){
        if(parents.size()<2)throw new IllegalArgumentException("Need at least two parents");
        var candidates=CropKind.cultivars();
        int[] weights=new int[candidates.size()];int total=0;
        for(int i=0;i<weights.length;i++){
            if(eligible.test(candidates.get(i)))for(CropKind p:parents)weights[i]+=weight(candidates.get(i),p);
            total+=weights[i];
        }
        if(total<=0)return CropKind.EMPTY;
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
