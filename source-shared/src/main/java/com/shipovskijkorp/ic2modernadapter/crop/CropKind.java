package com.shipovskijkorp.ic2modernadapter.crop;

import java.util.Arrays;
import java.util.List;

/** Stable crop identifiers and functional horticultural parameters. Never loads the legacy executable. */
public enum CropKind {
    EMPTY("empty",0,0,0,0,"","",""),
    WEED("weed",0,5,1,300,"ic2ma:weed","","weed"),
    WHEAT("wheat",1,7,2,200,"minecraft:wheat","minecraft:wheat_seeds","grain"),
    PUMPKIN("pumpkin",1,4,1,200,"minecraft:pumpkin","minecraft:pumpkin_seeds","fruit"),
    MELON("melon",2,4,1,250,"minecraft:melon_slice","minecraft:melon_seeds","fruit"),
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
    AURELIA("aurelia",6,5,2,750,"ic2ma:small_gold_dust","","metal"),
    SHINING("shining",6,5,2,750,"ic2ma:small_silver_dust","","metal"),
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
    BLAZEREED("blazereed",6,4,1,1200,"minecraft:blaze_rod","","reed"),
    BOBS_YER_UNCLE_RANKS_BERRIES("bobs_yer_uncle_ranks_berries",11,4,1,2200,"ic2ma:bobs_yer_uncle_ranks_berry","","metal"),
    CORIUM("corium",6,4,1,1200,"minecraft:leather","","fiber"),
    CORPSE_PLANT("corpse_plant",5,4,1,1000,"minecraft:rotten_flesh","","flower"),
    CREEPER_WEED("creeper_weed",7,4,1,1400,"minecraft:gunpowder","","weed"),
    DIAREED("diareed",12,4,1,2400,"ic2ma:small_diamond_dust","","reed"),
    EGG_PLANT("egg_plant",6,3,1,1200,"minecraft:egg","","flower"),
    ENDER_BLOSSOM("ender_blossom",10,4,1,2000,"minecraft:ender_pearl","","flower"),
    MEAT_ROSE("meat_rose",7,4,1,1400,"minecraft:beef","","flower"),
    MILK_WART("milk_wart",6,3,1,1200,"ic2ma:milk_wart","","wart"),
    OIL_BERRIES("oil_berries",9,3,1,1800,"ic2ma:oil_berry","","fruit"),
    SLIME_PLANT("slime_plant",6,4,1,1200,"minecraft:slime_ball","","fiber"),
    SPIDERNIP("spidernip",4,4,1,800,"minecraft:string","","flower"),
    TEARSTALKS("tearstalks",8,4,1,1600,"minecraft:ghast_tear","","reed"),
    WITHEREED("withereed",8,4,1,1600,"minecraft:coal","","reed");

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
    public int optimum(){return switch(this){case VENOMILIA,EATINGPLANT,COFFEE->4;default->stages;};}
    public boolean harvestable(int age){return switch(this){
        case EMPTY->false;case COFFEE,VENOMILIA->age>=4;case EATINGPLANT->age>=4&&age<6;
        case STICKREED->age>1;default->age>=stages;
    };}
    public String productAt(int age){return switch(this){
        case COFFEE->age==4?product:"";case VENOMILIA->age==5?product:"minecraft:purple_dye";
        case STICKREED->age<4?"minecraft:sugar_cane":product;default->product;
    };}
}
