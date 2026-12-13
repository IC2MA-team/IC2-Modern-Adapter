package com.shipovskijkorp.ic2modernadapter.reactor;

import java.util.List;

/** Tests game-world blast geometry without starting Minecraft. */
public final class ReactorBlastChecks {
    private static int checks;
    private static void yes(String what,boolean pass) {
        if(!pass) throw new AssertionError(what); checks++;
    }
    private static boolean hit(List<ReactorBlast.Hit> hits,int x,int y,int z) {
        return hits.stream().anyMatch(h->h.x()==x&&h.y()==y&&h.z()==z);
    }
    public static void main(String[] args) {
        checks=0;
        yes("ordinary ITNT or non-nuclear Nuke water", !ReactorBlast.usesSpecialWaterAbsorption(false,false,0));
        yes("nuclear Nuke water", ReactorBlast.usesSpecialWaterAbsorption(false,false,1));
        yes("reactor nuclear water", ReactorBlast.usesSpecialWaterAbsorption(false,true,0));
        yes("heat blast water", ReactorBlast.usesSpecialWaterAbsorption(true,false,0));
        yes("ordinary block cost",Math.abs(ReactorBlast.materialCost(6)-3.5)<.00001);
        yes("vessel cost",Math.abs(ReactorBlast.materialCost(90)-28.7)<.00001);
        yes("reinforced stone cost exceeds maximum",ReactorBlast.materialCost(180)>ReactorBlast.LIMIT);
        yes("negative resistance stops",ReactorBlast.materialCost(-1)==ReactorBlast.STOP);
        yes("extreme resistance remains intact",ReactorBlast.materialCost(3600000)==ReactorBlast.AIR);
        yes("power limit enforced",ReactorBlast.range(500)==ReactorBlast.range(45));
        yes("zero blast",new ReactorBlast(0,0,(x,y,z)->3.5F,List.of()).trace().isEmpty());
        var hits=new ReactorBlast(10,1,(x,y,z)-> x==0&&y==0&&z==0 ? ReactorBlast.AIR : 3.5F,List.of()).trace();
        yes("solid adjacent block destroyed",hit(hits,1,0,0));
        yes("no drop at high remaining power",hits.stream().filter(h->h.x()==1&&h.y()==0&&h.z()==0).noneMatch(ReactorBlast.Hit::mayDrop));
        yes("low-energy outer blocks allow drops",hits.stream().anyMatch(ReactorBlast.Hit::mayDrop));
        yes("no duplicate destroyed positions",hits.stream().map(h->h.x()+","+h.y()+","+h.z()).distinct().count()==hits.size());
        var shadow=new ReactorBlast(12,1,(x,y,z)->x==1 ? ReactorBlast.STOP : x==2 ? 3.5F : ReactorBlast.AIR,List.of()).trace();
        yes("unbreakable wall blocks all rays",!hit(shadow,2,0,0));
        var through=new ReactorBlast(12,1,(x,y,z)->x==1 ? ReactorBlast.AIR : x==2 ? 3.5F : ReactorBlast.AIR,List.of()).trace();
        yes("transparent medium permits rays",hit(through,2,0,0));
        yes("transparent block itself remains",!hit(through,1,0,0));
        var near=new ReactorBlast.Target(4.5,.5,.5);
        var far=new ReactorBlast.Target(100.5,.5,.5);
        new ReactorBlast(12,2,(x,y,z)->ReactorBlast.AIR,List.of(near,far)).trace();
        yes("nearby entities receive damage",near.damage()>0);
        yes("nearby entities receive knockback",near.push()>0&&near.push()<=60);
        yes("distant entities unaffected",far.damage()==0&&far.push()==0);
        var shielded=new ReactorBlast.Target(12.5,.5,.5);
        new ReactorBlast(12,2,(x,y,z)->x==1 ? ReactorBlast.STOP : ReactorBlast.AIR,List.of(shielded)).trace();
        yes("blocked rays do not damage shielded target",shielded.damage()==0);
        var vessel=new ReactorBlast(45,2,(x,y,z)->Math.max(Math.abs(x),Math.max(Math.abs(y),Math.abs(z)))==2 ? ReactorBlast.materialCost(90) : ReactorBlast.AIR,List.of()).trace();
        yes("full strength can break vessel",hit(vessel,2,0,0));
        var reinforced=new ReactorBlast(45,2,(x,y,z)->Math.max(Math.abs(x),Math.max(Math.abs(y),Math.abs(z)))==2 ? ReactorBlast.materialCost(180) : ReactorBlast.AIR,List.of()).trace();
        yes("reinforced shell survives max power",reinforced.isEmpty());
        System.out.println("Reactor blast checks passed: "+checks);
    }
}
