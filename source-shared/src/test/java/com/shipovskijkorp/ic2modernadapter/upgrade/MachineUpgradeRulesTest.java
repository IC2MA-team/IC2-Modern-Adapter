package com.shipovskijkorp.ic2modernadapter.upgrade;

import org.junit.jupiter.api.Test;
import com.shipovskijkorp.ic2modernadapter.machine.ProcessingUpgradeRates;
public class MachineUpgradeRulesTest {
 static long checks;
 static void ok(boolean b){checks++; if(!b)throw new AssertionError("check "+checks);}
 @Test void originalUpgradeScalingProfilesAndFilters(){
  var K=UpgradeKind.values();
  for(var k:K)ok(UpgradeKind.of(k.id)==k);
  ok(UpgradeKind.of("bogus")==null);
  String[] standard={"macerator","compressor","extractor","metal_former","solid_canner","electric_furnace","recycler"};
  for(String m:standard)for(var k:K)ok(UpgradeProfiles.accepts(m,k)==(k==UpgradeKind.OVERCLOCKER||k==UpgradeKind.TRANSFORMER||k==UpgradeKind.ENERGY_STORAGE||k==UpgradeKind.EJECTOR||k==UpgradeKind.ADVANCED_EJECTOR||k==UpgradeKind.PULLING||k==UpgradeKind.ADVANCED_PULLING));
  ok(!UpgradeProfiles.accepts("induction_furnace",UpgradeKind.OVERCLOCKER));
  ok(UpgradeProfiles.accepts("induction_furnace",UpgradeKind.REDSTONE_INVERTER));
  ok(UpgradeProfiles.accepts("ore_washing_plant",UpgradeKind.FLUID_PULLING));
  ok(!UpgradeProfiles.accepts("ore_washing_plant",UpgradeKind.FLUID_EJECTOR));
  ok(UpgradeProfiles.accepts("centrifuge",UpgradeKind.REDSTONE_INVERTER));
  ok(UpgradeProfiles.accepts("trading_terminal",UpgradeKind.REMOTE_INTERFACE));
  ok(!UpgradeProfiles.accepts("macerator",UpgradeKind.REMOTE_INTERFACE));
  ok(!UpgradeProfiles.accepts("unknown",UpgradeKind.EJECTOR));
  for(int n=0;n<=256;n++){
   int rate=n==0?0:(int)Math.pow(4,Math.min(4,n-1));
   ok(UpgradeKind.itemRate(n)==rate);ok(UpgradeKind.fluidRate(n)==50*rate);
   for(int base:new int[]{45,100,200,300,500})for(int demand:new int[]{1,2,3,4,10,16,48}){
    var r=ProcessingUpgradeRates.calculate(base,demand,base*demand,1,n,n,n);
    ok(r.ticks()>=1&&r.operations()>=1&&r.demand()>=1&&r.capacity()>=r.demand());ok(r.tier()==1+n);
    double len=base*64*Math.pow(.7,n);
    int ops=(int)Math.min(Math.ceil(64/len),Integer.MAX_VALUE);
    int ticks=Math.max(1,(int)Math.round(len*ops/64));
    int eu=(int)Math.min(Integer.MAX_VALUE,Math.round(demand*Math.pow(1.6,n)));
    long cap=Math.min(Integer.MAX_VALUE,base*demand+10000L*n+(long)ticks*eu);
    ok(r.ticks()==ticks&&r.operations()==ops&&r.demand()==eu&&r.capacity()==cap);
   }
  }
  for(int d=-2;d<=8;d++)for(int s=0;s<6;s++)ok(UpgradeKind.allowsSide(d,s)==(d<1||d>6||d==s+1));
  for(int a=0;a<=16;a++)for(int b=0;b<=16;b++)for(int v=0;v<=20;v++){
   ok(UpgradeFilterRules.matches(0,v,7,a,b));ok(UpgradeFilterRules.matches(1,v,7,a,b)==(v==7));
   ok(UpgradeFilterRules.matches(2,v,7,a,b)==(v>=a));ok(UpgradeFilterRules.matches(3,v,7,a,b)==(v<=a));
   ok(UpgradeFilterRules.matches(4,v,7,a,b)==(v>=Math.min(a,b)&&v<=Math.max(a,b)));
   ok(UpgradeFilterRules.matches(5,v,7,a,b)==(v==a));
  }
  for(int old=1;old<=100;old++)for(int next=1;next<=100;next++)for(int p=0;p<old;p++){
   int r=ProcessingUpgradeRates.rescaleProgress(p,old,next);ok(r>=0&&r<next);if(old==next)ok(r==p);
  }
  int x=0;for(int i=0;i<15;i++)x=UpgradeFilterRules.appendDigit(x,9);ok(x==Integer.MAX_VALUE);

 }
}
