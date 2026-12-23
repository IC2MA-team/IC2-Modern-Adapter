package com.shipovskijkorp.ic2modernadapter.crop;

import com.google.gson.JsonParser;
import com.shipovskijkorp.ic2modernadapter.resource.CropVisuals;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Random;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

final class CropRulesTest {
    @Test void catalogHasStableAndUniqueIdentities(){
        var ids=new HashSet<String>();
        for(var kind:CropKind.values()){
            assertTrue(ids.add(kind.id));
            assertSame(kind,CropKind.byId(kind.id));
            assertSame(kind,CropKind.byIndex(kind.ordinal()));
            if(kind!=CropKind.EMPTY)assertTrue(kind.stages>0&&kind.stages<=7);
        }
        assertEquals(51,CropKind.cultivars().size());
        assertSame(CropKind.WHEAT,CropKind.fromSeed("minecraft:wheat_seeds"));
        assertSame(CropKind.EMPTY,CropKind.fromSeed(""));
        assertSame(CropKind.EMPTY,CropKind.byId("invalid"));
    }
    @Test void inheritanceAndTierProgressionAreBounded(){
        var random=new Random(823);
        var a=new CropGenome(31,31,31);var b=new CropGenome(31,31,31);
        for(int i=0;i<10000;i++){
            var result=CropGenome.inherit(a,b,random);
            assertTrue(result.growth()>=29&&result.growth()<=31);
            assertTrue(result.gain()>=29&&result.gain()<=31);
            assertTrue(result.resistance()>=29&&result.resistance()<=31);
            var crop=CropGenome.breed(CropKind.WHEAT,CropKind.REED,random);
            assertTrue(crop!=CropKind.WEED&&crop!=CropKind.EMPTY);
        }
        assertEquals(new CropGenome(0,31,31),new CropGenome(-20,100,Integer.MAX_VALUE));
    }
    @Test void growingConditionsAndGainMatter(){
        var base=CropGenome.BASE;var improved=new CropGenome(20,20,20);
        assertFalse(CropKind.WHEAT.canGrow(1,0,200,100,true));
        assertTrue(base.growthPoints(CropKind.WHEAT,20,20,20,new Random(42))>base.growthPoints(CropKind.WHEAT,0,0,0,new Random(42)));
        assertTrue(improved.growthPoints(CropKind.WHEAT,10,10,10,new Random(42))>base.growthPoints(CropKind.WHEAT,10,10,10,new Random(42)));
        var rng=new Random(42);int low=0,high=0;
        for(int i=0;i<1000;i++){low+=base.yield(rng,CropKind.WHEAT);high+=improved.yield(rng,CropKind.WHEAT);}
        assertTrue(high>low*1.4);
    }
    @Test void survivalAndGrowthUseActualResistanceAndEnvironmentalWeights(){
        var fragile=new CropGenome(31,31,0);var resilient=new CropGenome(31,31,31);
        int dead=0;var rng=new Random(42);
        for(int i=0;i<1000;i++){
            if(fragile.growthPoints(CropKind.FERRU,-10,0,0,rng)<0)dead++;
            assertEquals(0,resilient.growthPoints(CropKind.FERRU,-10,0,0,rng));
        }
        assertTrue(dead>900);
        assertEquals(4,new CropGenome(0,0,0).parentChance());
        assertEquals(2,new CropGenome(30,0,31).parentChance());
        assertEquals(12,CropKind.REED.environmentWeight(10,0,0));
        assertEquals(13,CropKind.COCOA.environmentWeight(0,10,0));
        assertTrue(CropKind.COCOA.canGrow(1,0,0,3,true));
        assertFalse(CropKind.COCOA.canGrow(1,15,0,2,true));
        assertTrue(CropKind.RED_MUSHROOM.canGrow(1,15,1,0,true));
        assertFalse(CropKind.RED_MUSHROOM.canGrow(1,0,0,0,true));
        assertFalse(CropKind.REDWHEAT.canGrow(1,12,200,100,true));
        assertTrue(CropKind.REDWHEAT.canGrow(1,7,0,0,true));
        assertFalse(CropKind.EATINGPLANT.canGrow(3,15,0,0,false));
    }
    @Test void cropSpecificHarvestAndGrowthParity(){
        assertFalse(CropKind.WEED.harvestable(5));
        assertTrue(CropKind.REED.harvestable(2));
        assertTrue(CropKind.POTATO.harvestable(3));
        assertEquals(3,CropKind.POTATO.optimum());
        assertEquals(3,CropKind.MELON.regrow);
        assertEquals(150,CropKind.OAK_SAPLING.growthDuration(4));
        assertEquals(2200,CropKind.AURELIA.growthDuration(4));
        assertEquals(900,CropKind.COCOA.growthDuration(3));
        assertEquals(600,CropKind.PUMPKIN.growthDuration(3));
        assertEquals(2,CropKind.NETHER_WART.gainChance());
        assertEquals(.5,CropKind.REDWHEAT.gainChance());
        assertEquals(new CropGenome(3,0,2),CropKind.REED.seedGenome());
        assertEquals(4,CropKind.ROSE.seedAge());
        assertTrue(CropKind.VENOMILIA.isWeed(5,8));
        assertFalse(CropKind.VENOMILIA.isWeed(4,31));
        assertEquals(0,CropMachineRules.afterHarvestStack(CropMachineRules.afterHarvestStack(20)));
        assertEquals(0,CropMachineRules.afterHarvestStack(20));
        assertEquals(19,CropMachineRules.afterHarvestStack(19));
        assertEquals(0,CropMachineRules.afterHarvestStack(CropMachineRules.afterHarvestStack(40)));
        assertEquals(CropKind.EMPTY,CropGenome.breed(java.util.List.of(CropKind.WHEAT,CropKind.WHEAT),new Random(5),c->false));
    }
    @Test void everyCropStageHasAStateAndLocalArchiveSpriteReference(){
        var assets=new HashMap<String,byte[]>();CropVisuals.compile(assets);
        var state=JsonParser.parseString(new String(assets.get("blockstates/crop.json"),StandardCharsets.UTF_8)).getAsJsonObject();
        int expected=2;
        for(var crop:CropKind.values())for(int i=1;i<=crop.stages;i++){
            expected++;
            String id=crop.id+"_"+i;
            var model=assets.get("models/block/ic2ma_generated/crop/"+id+".json");
            assertNotNull(model,id);
            assertTrue(new String(model,StandardCharsets.UTF_8).contains("ic2ma:block/crop/"+id));
        }
        assertEquals(expected,state.getAsJsonArray("multipart").size());
        assertEquals(expected+1,assets.size());
        assertTrue(assets.keySet().stream().allMatch(k->k.endsWith(".json")));
    }
    @Test void slotsAndAnalyzerMatchBothMachineContracts(){
        assertEquals(20,CropMachineRules.size(false));
        assertEquals(16,CropMachineRules.size(true));
        assertEquals(10000,CropMachineRules.CAPACITY);
        assertEquals(2000,CropMachineRules.TANK_CAPACITY);
        assertEquals(10,CropMachineRules.scanCost(0));assertEquals(90,CropMachineRules.scanCost(1));
        assertEquals(900,CropMachineRules.scanCost(2));assertEquals(9000,CropMachineRules.scanCost(3));
        var offsets=new HashSet<CropMachineRules.Offset>();
        for(int i=0;i<243;i++){var offset=CropMachineRules.offset(i);assertTrue(offsets.add(offset));assertTrue(Math.abs(offset.x())<=4&&Math.abs(offset.z())<=4&&Math.abs(offset.y())<=1);}
        assertEquals(CropMachineRules.offset(0),CropMachineRules.offset(243));
    }
}
