package com.shipovskijkorp.ic2modernadapter.crop;

/** Loader-neutral inventory and scan geometry for the two crop machines. */
public final class CropMachineRules {
    private CropMachineRules(){}
    public static final int CAPACITY=10000,TANK_CAPACITY=2000,SCAN_COUNT=243;
    public static int discharge(boolean matron){return matron?11:15;}
    public static int upgrades(boolean matron){return discharge(matron)+1;}
    public static int size(boolean matron){return upgrades(matron)+4;}
    public record Offset(int x,int y,int z){}
    public static Offset offset(int index){int n=Math.floorMod(index,SCAN_COUNT);return new Offset(n%9-4,n/81-1,(n/9)%9-4);}
    public static long afterHarvestStack(long energy){return energy>=20?energy-20:energy;}
    public static int scanCost(int level){return switch(level){case 0->10;case 1->90;case 2->900;case 3->9000;default->0;};}
}
