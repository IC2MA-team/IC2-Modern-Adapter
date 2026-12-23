package com.shipovskijkorp.ic2modernadapter.crop;

import java.util.Set;

/** Functional breeding attributes: chemistry, food, defense, color and weed propensity. */
public record CropTraits(int chemistry,int food,int defense,int color,int weed,Set<String> tags) {
    private static CropTraits t(int a,int b,int c,int d,int e,String tags){
        return new CropTraits(a,b,c,d,e,Set.of(tags.split(" ")));
    }
    public static CropTraits of(CropKind kind){return switch(kind){
        case EMPTY->t(0,0,0,0,0,"empty");
        case WEED->t(0,0,1,0,5,"weed bad");
        case WHEAT->t(0,4,0,0,2,"yellow food wheat");
        case PUMPKIN->t(0,1,0,3,1,"orange decoration stem");
        case MELON->t(0,4,0,2,0,"green food stem");
        case DANDELION->t(1,1,0,5,1,"yellow flower");
        case ROSE->t(1,1,0,5,1,"red flower rose");
        case BLACKTHORN->t(1,1,0,5,1,"black flower rose");
        case TULIP->t(1,1,0,5,1,"purple flower tulip");
        case CYAZINT->t(1,1,0,5,1,"blue flower");
        case VENOMILIA->t(3,1,3,3,3,"purple flower tulip poison");
        case REED->t(0,0,1,0,2,"reed");
        case STICKREED->t(2,0,1,0,1,"reed resin");
        case COCOA->t(1,3,0,4,0,"brown food stem");
        case FLAX->t(1,1,2,0,1,"silk vine addictive");
        case FERRU->t(2,0,0,1,0,"gray leaves metal");
        case CYPRIUM->t(2,0,0,1,0,"orange leaves metal");
        case STAGNIUM->t(2,0,0,1,0,"shiny leaves metal");
        case PLUMBISCUS->t(2,0,0,1,0,"dense leaves metal");
        case AURELIA->t(2,0,0,2,0,"gold leaves metal");
        case SHINING->t(2,0,0,2,0,"silver leaves metal");
        case REDWHEAT->t(3,0,0,2,0,"red redstone wheat");
        case NETHER_WART->t(4,2,0,2,1,"red nether ingredient soulsand");
        case TERRA_WART->t(2,4,0,3,0,"blue aether consumable snow");
        case COFFEE->t(1,4,1,2,0,"leaves ingredient beans");
        case HOPS->t(2,2,0,1,1,"green ingredient wheat");
        case CARROTS->t(0,4,0,0,2,"orange food carrots");
        case POTATO->t(0,4,0,0,2,"yellow food potato");
        case RED_MUSHROOM->t(0,4,0,0,4,"red food mushroom");
        case BROWN_MUSHROOM->t(0,4,0,0,4,"brown food mushroom");
        case EATINGPLANT->t(1,1,3,1,4,"bad food");
        case BEETROOTS->t(0,4,0,1,2,"red food beetroot");
        case OAK_SAPLING,SPRUCE_SAPLING,BIRCH_SAPLING,JUNGLE_SAPLING,ACACIA_SAPLING,DARK_OAK_SAPLING->t(1,0,4,4,0,"leaves sapling green");
        case BLAZEREED->t(0,4,1,0,0,"fire blaze reed sulfur");
        case BOBS_YER_UNCLE_RANKS_BERRIES->t(4,0,8,2,9,"shiny vine emerald berylium crystal");
        case CORIUM->t(0,2,3,1,0,"cow silk vine");
        case CORPSE_PLANT->t(0,2,1,0,3,"toxic undead vine edible rotten");
        case CREEPER_WEED->t(3,0,5,1,3,"creeper vine explosive fire sulfur saltpeter coal");
        case DIAREED->t(5,0,10,2,10,"fire shiny reed coal diamond crystal");
        case EGG_PLANT->t(0,4,1,0,0,"chicken egg edible feather flower addictive");
        case ENDER_BLOSSOM->t(5,0,2,1,6,"ender flower shiny");
        case MEAT_ROSE->t(0,4,1,3,0,"edible flower cow chicken pig sheep");
        case MILK_WART->t(0,3,0,1,0,"edible milk cow");
        case OIL_BERRIES->t(6,1,2,1,12,"fire dark reed rotten coal oil");
        case SLIME_PLANT->t(3,0,0,0,2,"slime bouncy sticky bush");
        case SPIDERNIP->t(2,1,4,1,3,"toxic silk spider flower ingredient addictive");
        case TEARSTALKS->t(1,2,0,0,0,"healing nether ingredient reed ghast");
        case WITHEREED->t(2,0,4,1,3,"fire undead reed coal rotten wither");
    };}
    public static String discoveredBy(CropKind kind){return switch(kind){
        case COCOA,NETHER_WART,REED,DANDELION,ROSE->"Notch";
        case BLACKTHORN,TULIP,CYAZINT->"Alblaka";
        case STICKREED,REDWHEAT->"raa1337";case MELON->"Chao";case COFFEE->"Snoochy";
        case EATINGPLANT->"Hasudako";case FLAX->"Eloraam";case VENOMILIA->"raGan";
        case OAK_SAPLING,SPRUCE_SAPLING,BIRCH_SAPLING,JUNGLE_SAPLING,ACACIA_SAPLING,DARK_OAK_SAPLING->"Speiger";
        case BLAZEREED,MILK_WART->"Mr. Brain";case BOBS_YER_UNCLE_RANKS_BERRIES->"GenerikB";
        case CORIUM->"Gregorius Techneticies";case CORPSE_PLANT,SPIDERNIP->"Mr. Kenny";
        case CREEPER_WEED->"General Spaz";case DIAREED->"Diareed";case EGG_PLANT->"Link";
        case ENDER_BLOSSOM->"RichardG";case MEAT_ROSE->"VintageBeef";case OIL_BERRIES->"Spacetoad";
        case SLIME_PLANT,TEARSTALKS->"Neowulf";case WITHEREED->"CovertJaguar";
        default->"IC2 Team";
    };}
    public int similarity(CropTraits other){
        int score=10-Math.abs(chemistry-other.chemistry)-Math.abs(food-other.food)-Math.abs(defense-other.defense)
                -Math.abs(color-other.color)-Math.abs(weed-other.weed);
        for(String tag:tags)if(other.tags.contains(tag))score+=5;
        return score;
    }
}
