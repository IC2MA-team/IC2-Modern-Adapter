package com.shipovskijkorp.ic2modernadapter.crop;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** Server-owned genetics and growing conditions; rendering is synchronized through the block state. */
public abstract class CropPlotEntityBase extends BlockEntity {
    public static final int CYCLE=256;
    private static final int WATER_CAP=200,NUTRIENT_CAP=199,WEED_EX_CAP=150;
    private CropGenome genome=CropGenome.BASE;
    private int progress,water,nutrients,weedEx,scanLevel;
    private boolean eaten;
    protected CropPlotEntityBase(BlockEntityType<?> type, BlockPos pos,BlockState state){super(type,pos,state);}
    public CropKind crop(){return CropKind.byIndex(getBlockState().getValue(CropPlotBlockBase.KIND));}
    public int age(){return getBlockState().getValue(CropPlotBlockBase.AGE);}
    public CropGenome genome(){return genome;}
    public boolean crossed(){return getBlockState().getValue(CropPlotBlockBase.CROSSED);}
    public boolean mature(){return crop()!=CropKind.EMPTY&&age()>=crop().stages;}
    public boolean fertilize(boolean manual){if(nutrients>=100)return false;nutrients+=manual?100:90;setChanged();return true;}
    public boolean fertilize(){return fertilize(true);}
    public int storedWater(){return water;}
    public int storedNutrients(){return nutrients;}
    public int storedWeedEx(){return weedEx;}
    public int growthProgress(){return progress;}
    public int waterNeeded(){return WATER_CAP-water;}
    public int weedExNeeded(boolean manual){return Math.max(0,(manual?100:WEED_EX_CAP)-weedEx);}
    public int irrigate(int available){int added=Math.max(0,Math.min(waterNeeded(),available));water+=added;if(added>0)setChanged();return added;}
    public int applyWeedEx(int available,boolean manual){int added=Math.max(0,Math.min(weedExNeeded(manual),available));weedEx+=added;if(added>0)setChanged();return added;}
    public boolean canFertilize(){return nutrients<100;}
    public boolean plant(CropKind kind,CropGenome genes){return plant(kind,genes,0);}
    public boolean plant(CropKind kind,CropGenome genes,int scan){return plant(kind,genes,scan,1);}
    public boolean plant(CropKind kind,CropGenome genes,int scan,int size){
        if(crop()!=CropKind.EMPTY||crossed()||kind==CropKind.EMPTY||kind==CropKind.WEED)return false;
        replace(kind,genes,size,false);scanLevel=Math.max(0,Math.min(4,scan));setChanged();return true;
    }
    private void replace(CropKind kind,CropGenome genes,int size,boolean crosses){
        if(level==null||level.isClientSide())return;
        if(kind!=crop()||kind==CropKind.EMPTY){scanLevel=0;eaten=false;}
        genome=genes;progress=0;
        level.setBlock(worldPosition,getBlockState().setValue(CropPlotBlockBase.KIND,kind.ordinal())
                .setValue(CropPlotBlockBase.AGE,size).setValue(CropPlotBlockBase.CROSSED,crosses),3);
        setChanged();
    }
    public void clear(){replace(CropKind.EMPTY,CropGenome.BASE,0,false);}
    public boolean cross(){
        if(crop()!=CropKind.EMPTY||crossed())return false;
        replace(CropKind.EMPTY,CropGenome.BASE,0,true);return true;
    }
    public void tick(){
        if(!(level instanceof ServerLevel world))return;
        if(Math.floorMod(world.getGameTime()+worldPosition.asLong(),CYCLE)!=0)return;
        if(!world.getBlockState(worldPosition.below()).is(Blocks.FARMLAND)){
            world.destroyBlock(worldPosition,true);return;
        }
        Random rng=new Random(world.random.nextLong());
        CropKind kind=crop();
        if(kind==CropKind.EMPTY){
            if(crossed()){
                var neighbors=new ArrayList<CropPlotEntityBase>();
                for(Direction d:Direction.Plane.HORIZONTAL){
                    BlockPos p=worldPosition.relative(d);
                    if(world.hasChunkAt(p)&&world.getBlockEntity(p) instanceof CropPlotEntityBase c)neighbors.add(c);
                }
                if(rng.nextInt(3)==0){
                    var parents=neighbors.stream().filter(c->eligibleParent(world,c,rng)).toList();
                    if(parents.size()>=2){
                        var child=CropGenome.breed(parents.stream().map(CropPlotEntityBase::crop).toList(),rng,c->allowsGrowth(world,c,0));
                        if(child!=CropKind.EMPTY){
                            replace(child,CropGenome.inherit(parents.stream().map(CropPlotEntityBase::genome).toList(),rng),1,false);return;
                        }
                    }
                }
                if(neighbors.size()==1&&eligibleParent(world,neighbors.get(0),rng)){
                    var parent=neighbors.get(0);
                    replace(parent.crop(),parent.genome(),1,false);return;
                }
            }
            if(weedEx==0&&rng.nextInt(100)==0)replace(CropKind.WEED,new CropGenome(0,0,0),1,false);
            else if(weedEx>0&&rng.nextInt(10)==0)weedEx--;
            setChanged();return;
        }
        if(kind.isWeed(age(),genome.growth())&&rng.nextInt(50)-genome.growth()<=2){
            Direction side=Direction.Plane.HORIZONTAL.getRandomDirection(world.random);
            BlockPos near=worldPosition.relative(side);
            if(world.hasChunkAt(near)&&world.getBlockEntity(near) instanceof CropPlotEntityBase other){
                boolean empty=other.crop()==CropKind.EMPTY;
                boolean invasive=other.crop().isWeed(other.age(),other.genome.growth());
                if(empty||(!invasive&&rng.nextInt(32)>=other.genome.resistance())){
                    if(other.weedEx>0){other.weedEx=Math.max(0,other.weedEx-5);other.setChanged();}
                    else{
                        int g=Math.min(31,Math.max(genome.growth(),other.genome.growth())+(rng.nextBoolean()?1:0));
                        other.replace(CropKind.WEED,new CropGenome(g,0,0),1,false);
                    }
                }
            }
        }
        if(kind==CropKind.EATINGPLANT && age()>1){
            if(eaten){net.minecraft.world.level.block.Block.popResource(world,worldPosition,CropSeeds.item("minecraft:rotten_flesh",1));eaten=false;}
            var victims=world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(worldPosition).inflate(.5,0,.5).expandTowards(0,1,0),e->e.isAlive()&&!(e instanceof net.minecraft.world.entity.player.Player p&&(p.isCreative()||p.isSpectator())));
            if(!victims.isEmpty()){
                var victim=victims.get(rng.nextInt(victims.size()));
                victim.setDeltaMovement((worldPosition.getX()+.5-victim.getX())*.5,Math.min(victim.getDeltaMovement().y,-.05),(worldPosition.getZ()+.5-victim.getZ())*.5);
                victim.hurt(world.damageSources().cactus(),age()*2);
                boolean metal=false;
                if(victim instanceof net.minecraft.world.entity.player.Player player)for(ItemStack armor:player.getArmorSlots()){
                    String path=net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(armor.getItem()).getPath();
                    metal|=path.startsWith("iron_")||path.startsWith("golden_")||path.startsWith("chainmail_")||path.startsWith("bronze_");
                }
                if(!metal){
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,64,50));
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.INVISIBILITY,64));
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.BLINDNESS,64));
                }
                if(allowsGrowth(world,kind,age()))progress+=100;
                eaten=true;
            }
        }
        var terrain=terrain(world);
        if(kind==CropKind.NETHER_WART||kind==CropKind.TERRA_WART){
            boolean nether=kind==CropKind.NETHER_WART;
            if(rootsContain(world,nether?Blocks.SOUL_SAND:Blocks.SNOW_BLOCK)){if(!mature())progress+=100;}
            else if(rootsContain(world,nether?Blocks.SNOW_BLOCK:Blocks.SOUL_SAND)&&rng.nextInt(300)==0){
                kind=nether?CropKind.TERRA_WART:CropKind.NETHER_WART;
                // The two wart cultivars share the same size and genetic data.
                world.setBlock(worldPosition,getBlockState().setValue(CropPlotBlockBase.KIND,kind.ordinal()),3);
            }
        }
        if(allowsGrowth(world,kind,age())){
            int points=genome.growthPoints(kind,terrain.humidity(),terrain.nutrients(),terrain.air(),rng);
            if(points<0){clear();return;}
            progress+=points;
            int threshold=kind.growthDuration(age());
            if(kind==CropKind.EATINGPLANT)threshold=Math.max(1,(int)(threshold*(1/(1+terrain.air()/10f))/(terrain.special()?1.5f:1f)));
            if(progress>=threshold){progress=0;world.setBlock(worldPosition,getBlockState().setValue(CropPlotBlockBase.AGE,age()+1),3);}
        }
        if(water>0)water--;
        if(nutrients>0)nutrients--;
        setChanged();
    }
    private boolean eligibleParent(ServerLevel world,CropPlotEntityBase c,Random rng){
        return c.crop().canCross(c.age())&&allowsGrowth(world,c.crop(),0)&&c.genome.parentChance()>=rng.nextInt(16);
    }
    private boolean allowsGrowth(ServerLevel world,CropKind kind,int age){
        return kind.canGrow(age,world.getRawBrightness(worldPosition,0),water,nutrients,substrateAllows(world,kind,age));
    }
    private record Terrain(int humidity,int nutrients,int air,boolean special){}
    // The network codec exposes climate data on both supported game versions without loader internals.
    private static final java.util.Map<net.minecraft.world.level.biome.Biome,Float> RAINFALL=java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>());
    private Terrain terrain(ServerLevel world){
        var holder=world.getBiome(worldPosition);var biome=holder.value();
        float rain=RAINFALL.computeIfAbsent(biome,b->net.minecraft.world.level.biome.Biome.NETWORK_CODEC
                .encodeStart(com.mojang.serialization.JsonOps.INSTANCE,b).result()
                .filter(e->e.isJsonObject()&&e.getAsJsonObject().has("downfall")).map(e->e.getAsJsonObject().get("downfall").getAsFloat()).orElse(.5f));
        float t=biome.getBaseTemperature();int rainBonus=Math.max(-10,Math.min(10,(int)(25*rain-12.5)));
        int humidity=rainBonus+Math.max(-10,Math.min(10,(int)(Math.abs(rainBonus)*(-2*t*t+4*t-1))));
        var soil=world.getBlockState(worldPosition.below());
        humidity+=(soil.getValue(FarmBlock.MOISTURE)==7?2:0)+(water>=5?2:0)+(water+24)/25;
        var name=holder.unwrapKey().map(k->k.location().getPath()).orElse("");
        boolean swamp=name.contains("swamp"), mountain=holder.is(net.minecraft.tags.BiomeTags.IS_MOUNTAIN);
        int food=swamp||holder.is(net.minecraft.tags.BiomeTags.IS_JUNGLE)?10:
                name.contains("mushroom")||holder.is(net.minecraft.tags.BiomeTags.IS_FOREST)?5:holder.is(net.minecraft.tags.BiomeTags.IS_RIVER)?2:0;
        for(int i=2;i<=4;i++){if(!world.getBlockState(worldPosition.below(i)).is(Blocks.DIRT))break;food++;}
        food+=(nutrients+19)/20;
        int free=9;
        for(int x=-1;x<1;x++)for(int z=-1;z<1;z++){
            var pos=worldPosition.offset(x,0,z);
            if(world.hasChunkAt(pos)&&(world.getBlockState(pos).isSolidRender(world,pos)||world.getBlockEntity(pos) instanceof CropPlotEntityBase))free--;
        }
        int air=Math.max(0,Math.min(2,Math.floorDiv(worldPosition.getY()-40,15)))+free/2+(world.canSeeSky(worldPosition.above())?4:0);
        return new Terrain(humidity,food,air,swamp||mountain);
    }
    private boolean rootsContain(ServerLevel world,net.minecraft.world.level.block.Block wanted){
        for(int i=2;i<=4;i++){
            var state=world.getBlockState(worldPosition.below(i));
            if(state.isAir())return false;
            if(state.is(wanted))return true;
        }return false;
    }
    private boolean substrateAllows(ServerLevel world,CropKind kind,int age){
        if(kind==CropKind.EATINGPLANT&&age>=3)return rootsContain(world,Blocks.LAVA);
        if(age<kind.stages-1)return true;
        String metal=switch(kind){
            case FERRU -> "iron";case CYPRIUM -> "copper";case STAGNIUM -> "tin";
            case PLUMBISCUS -> "lead";case AURELIA -> "gold";case SHINING -> "silver";
            default -> "";
        };
        if(metal.isEmpty())return true;
        for(int i=2;i<=4;i++){
            BlockPos p=worldPosition.below(i);if(!world.hasChunkAt(p))continue;
            var state=world.getBlockState(p);if(state.isAir())return false;
            String name=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(state.getBlock()).getPath();
            if(name.equals(metal+"_ore")||name.equals("deepslate_"+metal+"_ore")||name.equals(metal+"_block"))return true;
        }
        return false;
    }
    public boolean contact(net.minecraft.world.entity.LivingEntity victim){
        if(!(level instanceof ServerLevel world)||crop()==CropKind.EMPTY)return false;
        if(victim instanceof net.minecraft.world.entity.player.Player p&&(p.isCreative()||p.isSpectator()))return false;
        boolean poisoned=false;
        if(crop()==CropKind.VENOMILIA&&age()==5&&
                (!(victim instanceof net.minecraft.world.entity.player.Player p)||!p.isShiftKeyDown()||world.random.nextInt(50)==0)){
            victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,(5+world.random.nextInt(10))*20));
            world.setBlock(worldPosition,getBlockState().setValue(CropPlotBlockBase.AGE,4),3);setChanged();poisoned=true;
        }
        if(crop()!=CropKind.WEED&&victim.isSprinting()&&world.random.nextInt(100)==0&&world.random.nextInt(40)>genome.resistance()){
            clear();
            world.setBlock(worldPosition.below(),Blocks.DIRT.defaultBlockState(),3);
        }
        return poisoned;
    }
    public boolean harvestable(){return crop().harvestable(age());}
    public boolean optimalHarvest(){return harvestable()&&(age()==crop().optimum()||mature());}
    public List<ItemStack> harvest(){
        if(!(level instanceof ServerLevel world)||!harvestable())return List.of();
        CropKind kind=crop();Random rng=new Random(world.random.nextLong());
        List<ItemStack> drops=productDrops(rng);
        if(kind==CropKind.WEED){clear();return drops;}
        int size=kind==CropKind.STICKREED?(age()==4?3-rng.nextInt(3):1):kind.regrow;
        replace(kind,genome,size,false);return drops;
    }
    private List<ItemStack> productDrops(Random random){
        CropKind kind=crop();
        if(!harvestable())return List.of();
        int n=genome.yield(random,kind);
        var drops=new ArrayList<ItemStack>();
        for(int i=0;i<n;i++){
            String product=kind.productAt(age());
            int count=1;
            if(kind==CropKind.REED||kind==CropKind.STICKREED&&age()<4)count=age()-1;
            if(kind==CropKind.REDWHEAT&&level!=null&&!level.hasNeighborSignal(worldPosition)&&!random.nextBoolean())product="minecraft:wheat";
            if(kind==CropKind.MELON){if(random.nextInt(3)==0)product="minecraft:melon";else count=2+random.nextInt(4);}
            if(kind==CropKind.POTATO&&age()==4&&random.nextInt(20)==0)product="minecraft:poisonous_potato";
            addGain(drops,product,count,random);
            List<String> special=switch(kind){
                case BLAZEREED->List.of("minecraft:blaze_rod","ic2ma:sulfur_dust");
                case DIAREED->List.of("minecraft:diamond");
                case BOBS_YER_UNCLE_RANKS_BERRIES->List.of("minecraft:emerald");
                case CORPSE_PLANT->List.of("minecraft:bone","minecraft:bone_meal","minecraft:bone_meal");
                case EGG_PLANT->List.of("minecraft:chicken","minecraft:feather","minecraft:feather","minecraft:feather");
                case ENDER_BLOSSOM->List.of("minecraft:ender_pearl","minecraft:ender_pearl","minecraft:ender_eye");
                case SPIDERNIP->List.of("minecraft:spider_eye","minecraft:cobweb");
                case WITHEREED->List.of("minecraft:coal","minecraft:coal");
                case MEAT_ROSE->List.of("minecraft:beef","minecraft:porkchop","minecraft:chicken","minecraft:mutton");
                default->List.of();
            };
            if(!special.isEmpty()){int roll=random.nextInt(2*special.size()+2);if(roll<special.size())addGain(drops,special.get(roll),1,random);}
            if(kind.family.equals("tree")){
                if(random.nextInt(4)==0)addGain(drops,kind.seed,1,random);
                if(kind==CropKind.OAK_SAPLING&&random.nextInt(4)==0)addGain(drops,"minecraft:apple",1,random);
            }
        }
        return drops;
    }
    private void addGain(List<ItemStack> drops,String id,int count,Random random){
        var stack=CropSeeds.item(id,count);
        if(!stack.isEmpty()){
            stack.grow(genome.extraGain(random));
            drops.add(stack);
        }
    }
    /** Removing a plot recovers its sticks. Mature plants can yield products and viable genomes. */
    public List<ItemStack> uprootDrops(Random rng){
        var result=new ArrayList<ItemStack>();
        var sticks=CropSeeds.item("ic2ma:crop_stick",crossed()?2:1);result.add(sticks);
        if(crop()!=CropKind.EMPTY&&crop()!=CropKind.WEED&&age()>=2){
            for(int i=0;i<genome.seedCount(rng,crop(),age(),harvestable());i++)result.add(seedDrop(rng));
        }
        return result;
    }
    private ItemStack seedDrop(Random random){
        var kind=crop();
        if(kind.vanillaSeeds()&&genome.growth()<=1&&genome.gain()<=1&&genome.resistance()<=1){
            return CropSeeds.item(kind.seed,kind==CropKind.PUMPKIN?1+random.nextInt(3):kind==CropKind.MELON?1+random.nextInt(2):1);
        }
        return CropSeeds.create(kind,genome,scanLevel);
    }
    public List<ItemStack> pick(){
        if(!(level instanceof ServerLevel world)||crop()==CropKind.EMPTY||crop()==CropKind.WEED)return List.of();
        var result=new ArrayList<ItemStack>();
        var random=new Random(world.random.nextLong());
        if(crop()!=CropKind.WEED)for(int i=0;i<genome.seedCount(random,crop(),age(),harvestable());i++)result.add(seedDrop(random));
        clear();return result;
    }
    protected void saveCrop(CompoundTag tag){
        tag.putBoolean("Eaten",eaten);tag.putInt("ScanLevel",scanLevel);tag.putInt("Growth",genome.growth());tag.putInt("Gain",genome.gain());tag.putInt("Resistance",genome.resistance());
        tag.putInt("Progress",progress);tag.putInt("Water",water);tag.putInt("Nutrients",nutrients);tag.putInt("WeedEx",weedEx);
    }
    protected void loadCrop(CompoundTag tag){
        eaten=tag.getBoolean("Eaten");genome=new CropGenome(tag.getInt("Growth"),tag.getInt("Gain"),tag.getInt("Resistance"));scanLevel=Math.max(0,Math.min(4,tag.getInt("ScanLevel")));
        progress=Math.max(0,Math.min(10000,tag.getInt("Progress")));water=Math.max(0,Math.min(WATER_CAP,tag.getInt("Water")));
        nutrients=Math.max(0,Math.min(NUTRIENT_CAP,tag.getInt("Nutrients")));weedEx=Math.max(0,Math.min(WEED_EX_CAP,tag.getInt("WeedEx")));
    }
}
