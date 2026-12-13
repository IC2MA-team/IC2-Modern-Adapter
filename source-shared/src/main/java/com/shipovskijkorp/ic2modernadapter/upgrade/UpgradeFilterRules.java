package com.shipovskijkorp.ic2modernadapter.upgrade;

/** Numeric comparisons for the advanced modules. Modern item IDs replace old metadata subtypes. */
public final class UpgradeFilterRules {
    public static final int IGNORE=0, SAMPLE=1, AT_LEAST=2, AT_MOST=3, RANGE=4, EQUAL=5;
    public static final int DATA_IGNORE=0, DATA_SUBSET=1, DATA_EXACT=2;
    private UpgradeFilterRules() {}
    public static int mode(int raw) {return raw>=0&&raw<=EQUAL?raw:IGNORE;}
    public static int dataMode(int raw) {return raw>=0&&raw<=DATA_EXACT?raw:DATA_IGNORE;}
    public static boolean numeric(int mode){return mode>=AT_LEAST&&mode<=EQUAL;}
    public static boolean matches(int mode,long value,long sample,int a,int b){
        return switch(mode(mode)){
            case SAMPLE -> value==sample;
            case AT_LEAST -> value>=a;
            case AT_MOST -> value<=a;
            case RANGE -> value>=Math.min(a,b)&&value<=Math.max(a,b);
            case EQUAL -> value==a;
            default -> true;
        };
    }
    public static int appendDigit(int current,int digit){
        if(digit<0||digit>9) return Math.max(0,current);
        return (int)Math.min(Integer.MAX_VALUE,Math.max(0,current)*10L+digit);
    }
}
