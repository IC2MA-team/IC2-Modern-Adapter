package com.shipovskijkorp.ic2modernadapter.crop;

import java.util.Arrays;
import java.util.List;

/** Stable crop identifiers and functional horticultural parameters. Never loads the legacy executable. */
public enum CropKind {
    EMPTY("empty",0,0,0,0,"","",""),
    WEED("weed",0,5,1,300,"ic2ma:weed","","weed"),
    WHEAT("wheat",1,7,2,200,"minecraft:wheat","minecraft:wheat_seeds","grain"),
    PUMPKIN("pumpkin",1,4,3,200,"minecraft:pumpkin","minecraft:pumpkin_seeds","fruit"),
    MELON("melon",2,4,3,250,"minecraft:melon_slice","minecraft:melon_seeds","fruit"),
    DANDELION("dandelion",2,4,3,400,"minecraft:yellow_dye","minecraft:dandelion","flower"),
    ROSE("rose",2,4,3,400,"minecraft:red_dye","minecraft:poppy","flower"),
    BLACKTHORN("blackthorn",2,4,3,400,"minecraft:black_dye","","flower"),
    TULIP("tulip",2,4,3,400,"minecraft:purple_dye","","flower"),
    CYAZINT("cyazint",2,4,3,400,"minecraft:blue_dye","","flower"),
    VENOMILIA("venomilia",3,6,3,400,"ic2ma:grin_powder","","flower"),
    REED("reed",2,3,1,200,"minecraft:sugar_cane","minecraft:sugar_cane","reed"),
    STICKREED("stickreed",4,4,2,100,"ic2ma:resin","","reed"),
    COCOA("cocoa",3,4,3,400,"minecraft:cocoa_beans","minecraft:cocoa_beans","fruit"),
    FLAX("flax",2,4,1,400,"minecraft:string","","fiber"),
    FERRU("ferru",6,4,2,800,"ic2ma:small_iron_dust","","metal"),
    CYPRIUM("cyprium",6,4,2,800,"ic2ma:small_copper_dust","","metal"),
    STAGNIUM("stagnium",6,4,2,800,"ic2ma:small_tin_dust","","metal"),
    PLUMBISCUS("plumbiscus",6,4,2,800,"ic2ma:small_lead_dust","","metal"),
    AURELIA("aurelia",6,5,1,750,"ic2ma:small_gold_dust","","metal"),
    SHINING("shining",6,5,1,750,"ic2ma:small_silver_dust","","metal"),
    REDWHEAT("redwheat",6,7,2,600,"minecraft:redstone","","grain"),
    NETHER_WART("nether_wart",5,3,1,1000,"minecraft:nether_wart","minecraft:nether_wart","wart"),
    TERRA_WART("terra_wart",5,3,1,1000,"ic2ma:terra_wart","ic2ma:terra_wart","wart"),
    COFFEE("coffee",7,5,3,600,"ic2ma:coffee_beans","ic2ma:coffee_beans","fruit"),
    HOPS("hops",5,7,3,600,"ic2ma:hops","","fruit"),
    CARROTS("carrots",2,3,1,400,"minecraft:carrot","minecraft:carrot","root"),
    POTATO("potato",2,4,1,400,"minecraft:potato","minecraft:potato","root"),
    RED_MUSHROOM("red_mushroom",2,3,1,200,"minecraft:red_mushroom","minecraft:red_mushroom","fungus"),
    BROWN_MUSHROOM("brown_mushroom",2,3,1,200,"minecraft:brown_mushroom","minecraft:brown_mushroom","fungus"),
    EATINGPLANT("eatingplant",6,6,1,1200,"minecraft:cactus","minecraft:cactus","flower"),
    BEETROOTS("beetroots",1,3,1,200,"minecraft:beetroot","minecraft:beetroot_seeds","root"),
    OAK_SAPLING("oak_sapling",3,5,4,600,"minecraft:oak_log","minecraft:oak_sapling","tree"),
    SPRUCE_SAPLING("spruce_sapling",3,5,4,600,"minecraft:spruce_log","minecraft:spruce_sapling","tree"),
    BIRCH_SAPLING("birch_sapling",3,5,4,600,"minecraft:birch_log","minecraft:birch_sapling","tree"),
    JUNGLE_SAPLING("jungle_sapling",3,5,4,600,"minecraft:jungle_log","minecraft:jungle_sapling","tree"),
    ACACIA_SAPLING("acacia_sapling",3,5,4,600,"minecraft:acacia_log","minecraft:acacia_sapling","tree"),
    DARK_OAK_SAPLING("dark_oak_sapling",3,5,4,600,"minecraft:dark_oak_log","minecraft:dark_oak_sapling","tree"),
    BLAZEREED("blazereed",6,4,1,1200,"minecraft:blaze_powder","","reed"),
    BOBS_YER_UNCLE_RANKS_BERRIES("bobs_yer_uncle_ranks_berries",11,4,1,2200,"ic2ma:bobs_yer_uncle_ranks_berry","","metal"),
    CORIUM("corium",6,4,1,1200,"minecraft:leather","","fiber"),
    CORPSE_PLANT("corpse_plant",5,4,1,1000,"minecraft:rotten_flesh","","flower"),
    CREEPER_WEED("creeper_weed",7,4,1,1400,"minecraft:gunpowder","","weed"),
    DIAREED("diareed",12,4,1,2400,"ic2ma:small_diamond_dust","","reed"),
    EGG_PLANT("egg_plant",6,3,2,5400,"minecraft:egg","","flower"),
    ENDER_BLOSSOM("ender_blossom",10,4,1,2000,"ic2ma:ender_pearl_dust","","flower"),
    MEAT_ROSE("meat_rose",7,4,1,10500,"minecraft:pink_dye","","flower"),
    MILK_WART("milk_wart",6,3,1,5400,"ic2ma:milk_wart","ic2ma:milk_wart","wart"),
    OIL_BERRIES("oil_berries",9,3,1,1800,"ic2ma:oil_berry","","fruit"),
    SLIME_PLANT("slime_plant",6,4,3,1200,"minecraft:slime_ball","","fiber"),
    SPIDERNIP("spidernip",4,4,1,2400,"minecraft:string","","flower"),
    TEARSTALKS("tearstalks",8,4,1,1600,"minecraft:ghast_tear","","reed"),
    WITHEREED("withereed",8,4,1,1600,"ic2ma:coal_dust","","reed");

    public final String id, product, seed, family;
    public final int tier, stages, regrow, duration;

    CropKind(String id,int tier,int stages,int regrow,int duration,String product,String seed,String family) {
        this.id=id; this.tier=tier; this.stages=stages; this.regrow=regrow;
        this.duration=duration; this.product=product; this.seed=seed; this.family=family;
    }
    public static CropKind byId(String id) { return Arrays.stream(values()).filter(c -> c.id.equals(id)).findFirst().orElse(EMPTY); }
    public static CropKind byIndex(int index) { return index >= 0 && index < values().length ? values()[index] : EMPTY; }
    public static CropKind fromSeed(String id) { return id.isEmpty() ? EMPTY : Arrays.stream(values()).filter(c -> c.seed.equals(id)).findFirst().orElse(EMPTY); }
    public static List<CropKind> cultivars() { return Arrays.stream(values()).filter(c -> c != EMPTY && c != WEED).toList(); }
    public boolean isMetal() { return family.equals("metal"); }
    public int optimum(){return switch(this){case VENOMILIA,EATINGPLANT,COFFEE->4;case POTATO->3;case WEED->1;default->stages;};}
    public boolean harvestable(int age){return switch(this){
        case EMPTY,WEED->false;case COFFEE,VENOMILIA->age>=4;case EATINGPLANT->age>=4&&age<6;
        case STICKREED,REED->age>1;case POTATO->age>=3;default->age>=stages;
    };}
    public boolean generic(){return ordinal()>=BLAZEREED.ordinal();}
    public boolean canCross(int age){return this!=EMPTY&&this!=WEED&&(generic()?age+2>stages:age>=3);}
    public boolean isWeed(int age,int growth){return this==VENOMILIA?age==5&&growth>=8:age>=2&&(this==WEED||growth>=24);}
    public boolean vanillaSeeds(){return this==WHEAT||this==PUMPKIN||this==MELON||this==CARROTS||this==BEETROOTS;}
    public CropGenome seedGenome(){return switch(this){case REED->new CropGenome(3,0,2);case COCOA->new CropGenome(0,0,0);default->CropGenome.BASE;};}
    public int seedAge(){return switch(this){case DANDELION,ROSE->4;default->1;};}
    public double gainChance(){return switch(this){case REDWHEAT->.5;case NETHER_WART->2.0;case TERRA_WART->.8;case FERRU,CYPRIUM,STAGNIUM,PLUMBISCUS->Math.pow(.95,tier)*.5;default->Math.pow(.95,tier);};}
    public int growthDuration(int age){return switch(this){
        case PUMPKIN->age==3?600:duration;case MELON->age==3?700:duration;
        case DANDELION,ROSE,BLACKTHORN,TULIP,CYAZINT->age==3?600:duration;
        case VENOMILIA->age>=3?600:400;case COCOA->age==3?900:400;
        case COFFEE->age==3?tier*100:age==4?tier*300:tier*200;
        case FERRU,CYPRIUM,STAGNIUM,PLUMBISCUS->age==3?2000:800;
        case AURELIA,SHINING->age==4?2200:750;
        case OAK_SAPLING,SPRUCE_SAPLING,BIRCH_SAPLING,JUNGLE_SAPLING,ACACIA_SAPLING,DARK_OAK_SAPLING->age>=4?150:600;
        default->duration;
    };}
    public int environmentWeight(int humidity,int food,int air){return switch(this){
        case PUMPKIN,MELON->(int)(humidity*1.1+food*.9+air);
        case REED,STICKREED->(int)(humidity*1.2+food+air*.8);
        case COCOA->(int)(humidity*.8+food*1.3+air*.9);
        case COFFEE->(int)(humidity*.4+food*1.4+air*1.2);
        default->humidity+food+air;
    };}
    public boolean canGrow(int age,int light,int water,int nutrients,boolean substrate){
        if(age>=stages||!substrate||this==EMPTY)return false;
        return switch(this){
            case RED_MUSHROOM,BROWN_MUSHROOM->water>0;
            case REDWHEAT->light>=5&&light<=10;
            case VENOMILIA->age>4||light>=12;
            case DANDELION,ROSE,BLACKTHORN,TULIP,CYAZINT->light>=12;
            case COCOA->nutrients>=3;
            case EATINGPLANT->age<3||light>10;
            case WHEAT,PUMPKIN,MELON,CARROTS,BEETROOTS,POTATO,FLAX,HOPS,COFFEE,OAK_SAPLING,SPRUCE_SAPLING,BIRCH_SAPLING,JUNGLE_SAPLING,ACACIA_SAPLING,DARK_OAK_SAPLING->light>=9;
            default->true;
        };
    }
    public String productAt(int age){return switch(this){
        case COFFEE->age==4?product:"";case VENOMILIA->age==5?product:"minecraft:purple_dye";
        case STICKREED->age<4?"minecraft:sugar_cane":product;default->product;
    };}
}
