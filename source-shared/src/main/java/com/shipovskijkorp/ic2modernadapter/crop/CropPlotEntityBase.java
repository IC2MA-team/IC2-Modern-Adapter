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
    protected CropPlotEntityBase(BlockEntityType<?> type, BlockPos pos,BlockState state){super(type,pos,state);}
    public CropKind crop(){return CropKind.byIndex(getBlockState().getValue(CropPlotBlockBase.KIND));}
    public int age(){return getBlockState().getValue(CropPlotBlockBase.AGE);}
    public CropGenome genome(){return genome;}
    public boolean crossed(){return getBlockState().getValue(CropPlotBlockBase.CROSSED);}
    public boolean mature(){return crop()!=CropKind.EMPTY&&age()>=crop().stages;}
    public boolean fertilize(boolean manual){if(nutrients>=100)return false;nutrients+=manual?100:90;setChanged();return true;}
    public boolean fertilize(){return fertilize(true);}
    public int waterNeeded(){return WATER_CAP-water;}
    public int weedExNeeded(boolean manual){return Math.max(0,(manual?100:WEED_EX_CAP)-weedEx);}
    public int irrigate(int available){int added=Math.max(0,Math.min(waterNeeded(),available));water+=added;if(added>0)setChanged();return added;}
    public int applyWeedEx(int available,boolean manual){int added=Math.max(0,Math.min(weedExNeeded(manual),available));weedEx+=added;if(added>0)setChanged();return added;}
    public boolean canFertilize(){return nutrients<100;}
    public boolean plant(CropKind kind,CropGenome genes){return plant(kind,genes,0);}
    public boolean plant(CropKind kind,CropGenome genes,int scan){
        if(crop()!=CropKind.EMPTY||crossed()||kind==CropKind.EMPTY||kind==CropKind.WEED)return false;
        replace(kind,genes,1,false);scanLevel=Math.max(0,Math.min(4,scan));setChanged();return true;
    }
    private void replace(CropKind kind,CropGenome genes,int size,boolean crosses){
        if(level==null||level.isClientSide())return;
        if(kind!=crop()||kind==CropKind.EMPTY)scanLevel=0;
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
        boolean protectedFromWeeds=weedEx>0;
        if(weedEx>0)weedEx--;
        if(kind==CropKind.EMPTY){
            if(crossed()){
                var parents=new ArrayList<CropPlotEntityBase>();
                for(Direction d:Direction.Plane.HORIZONTAL){
                    BlockPos p=worldPosition.relative(d);
                    if(world.hasChunkAt(p)&&world.getBlockEntity(p) instanceof CropPlotEntityBase c&&c.age()>=3&&c.crop()!=CropKind.WEED&&c.crop()!=CropKind.EMPTY)parents.add(c);
                }
                if(parents.size()>=2&&rng.nextInt(3)==0){
                    replace(CropGenome.breed(parents.stream().map(CropPlotEntityBase::crop).toList(),rng),CropGenome.inherit(parents.stream().map(CropPlotEntityBase::genome).toList(),rng),1,false);return;
                }
            }
            if(!protectedFromWeeds&&rng.nextInt(50)==0)replace(CropKind.WEED,CropGenome.BASE,1,false);
            setChanged();return;
        }
        if(kind==CropKind.WEED||(!protectedFromWeeds&&genome.growth()>=24)){
            if(!protectedFromWeeds&&age()>=kind.stages&&rng.nextInt(4)==0){
                Direction side=Direction.Plane.HORIZONTAL.getRandomDirection(world.random);
                BlockPos near=worldPosition.relative(side);
                if(world.hasChunkAt(near)&&world.getBlockEntity(near) instanceof CropPlotEntityBase other
                        &&other.weedEx==0&&other.crop()!=CropKind.WEED
                        &&rng.nextInt(32)>=other.genome.resistance()){
                    other.replace(CropKind.WEED,CropGenome.BASE,1,false);
                }
            }
            if(protectedFromWeeds&&kind==CropKind.WEED){clear();return;}
        }
        if(kind==CropKind.EATINGPLANT && age()>1){
            var victims=world.getEntitiesOfClass(net.minecraft.world.entity.LivingEntity.class,
                new net.minecraft.world.phys.AABB(worldPosition).inflate(.5,1,.5),e->e.isAlive()&&!(e instanceof net.minecraft.world.entity.player.Player p&&(p.isCreative()||p.isSpectator())));
            if(!victims.isEmpty()){
                var victim=victims.get(rng.nextInt(victims.size()));
                victim.hurt(world.damageSources().cactus(),age()*2);
                victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN,64,4));
                if(!victim.isAlive())net.minecraft.world.level.block.Block.popResource(world,worldPosition,CropSeeds.item("minecraft:slime_ball",1));
            }
        }
        if(!mature()){
            int light=world.getRawBrightness(worldPosition,0);
            boolean fungal=kind.family.equals("fungus"), nether=kind==CropKind.NETHER_WART;
            boolean usableLight=fungal?light<=10:kind==CropKind.REDWHEAT?light>=5&&light<=10:kind==CropKind.VENOMILIA?(age()<=4?light>=12:age()==5):nether||light>=9;
            if(usableLight && substrateAllows(world,kind,age())){
                BlockState soil=world.getBlockState(worldPosition.below());
                int humidity=soil.hasProperty(FarmBlock.MOISTURE)?soil.getValue(FarmBlock.MOISTURE):0;
                humidity+=water>0?10:0;
                int air=world.canSeeSky(worldPosition)?10:5;
                int food=3+(nutrients>0?10:0);
                if(world.isRainingAt(worldPosition.above()))humidity+=5;
                int points=genome.growthPoints(kind,humidity,food,air,rng);
                if(points<0){clear();return;}
                progress+=points;
                int threshold=duration(kind,age());
                if(progress>=threshold){progress-=threshold;world.setBlock(worldPosition,getBlockState().setValue(CropPlotBlockBase.AGE,age()+1),3);}

            }
        }
        if(water>0)water--;
        if(nutrients>0)nutrients--;
        setChanged();
    }
    private static int duration(CropKind kind,int age){
        if(kind.isMetal()&&age==kind.stages-1)return kind.stages==5?2200:2000;
        if(kind==CropKind.STICKREED&&age==3)return 400;
        return Math.max(100,kind.duration);
    }
    private boolean substrateAllows(ServerLevel world,CropKind kind,int age){
        if(age<kind.stages-1)return true;
        String metal=switch(kind){
            case FERRU -> "iron";case CYPRIUM -> "copper";case STAGNIUM -> "tin";
            case PLUMBISCUS -> "lead";case AURELIA -> "gold";case SHINING -> "silver";
            default -> "";
        };
        if(metal.isEmpty())return true;
        for(int i=2;i<=4;i++){
            BlockPos p=worldPosition.below(i);if(!world.hasChunkAt(p))continue;
            String name=net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(world.getBlockState(p).getBlock()).getPath();
            if(name.equals(metal+"_ore")||name.equals("deepslate_"+metal+"_ore")||name.equals(metal+"_block"))return true;
        }
        return false;
    }
    public boolean contact(net.minecraft.world.entity.LivingEntity victim){
        if(!(level instanceof ServerLevel world)||crop()!=CropKind.VENOMILIA||age()!=5)return false;
        if(victim instanceof net.minecraft.world.entity.player.Player p&&(p.isCreative()||p.isSpectator()||(p.isShiftKeyDown()&&world.random.nextInt(50)!=0)))return false;
        victim.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.POISON,(5+world.random.nextInt(10))*20));
        world.setBlock(worldPosition,getBlockState().setValue(CropPlotBlockBase.AGE,4),3);setChanged();return true;
    }
    public boolean harvestable(){return crop().harvestable(age());}
    public boolean optimalHarvest(){return harvestable()&&(age()==crop().optimum()||mature());}
    public List<ItemStack> harvest(){
        if(!(level instanceof ServerLevel world)||!harvestable())return List.of();
        CropKind kind=crop();Random rng=new Random(world.random.nextLong());
        List<ItemStack> drops=productDrops(rng);
        if(kind==CropKind.WEED){clear();return drops;}
        int size=kind==CropKind.STICKREED?(age()==4?1+rng.nextInt(3):1):kind.regrow;
        replace(kind,genome,size,false);return drops;
    }
    private List<ItemStack> productDrops(Random random){
        CropKind kind=crop();
        if(!harvestable())return List.of();
        String product=kind.productAt(age());
        int n=kind==CropKind.WEED?age():genome.yield(random,kind);
        if(kind==CropKind.STICKREED&&age()<4)n*=age()-1;
        ItemStack stack=CropSeeds.item(product,n);
        if(stack.isEmpty())return List.of();
        var drops=new ArrayList<ItemStack>();drops.add(stack);
        if(kind.family.equals("tree")){
            int extra=0;for(int i=0;i<n;i++)if(random.nextInt(4)==0)extra++;
            if(extra>0)drops.add(CropSeeds.item(kind.seed,extra));
        }
        return drops;
    }
    /** Removing a plot recovers its sticks. Mature plants can yield products and viable genomes. */
    public List<ItemStack> uprootDrops(Random rng){
        var result=new ArrayList<ItemStack>();
        var sticks=CropSeeds.item("ic2ma:crop_stick",crossed()?2:1);result.add(sticks);
        if(crop()!=CropKind.EMPTY&&crop()!=CropKind.WEED&&age()>=2){
            for(int i=0;i<genome.seedCount(rng,crop(),age(),harvestable());i++)result.add(CropSeeds.create(crop(),genome,scanLevel));
        }
        result.addAll(productDrops(rng));return result;
    }
    public List<ItemStack> pick(){
        if(!(level instanceof ServerLevel world)||crop()==CropKind.EMPTY)return List.of();
        var result=new ArrayList<ItemStack>();
        var random=new Random(world.random.nextLong());
        if(crop()!=CropKind.WEED)for(int i=0;i<genome.seedCount(random,crop(),age(),harvestable());i++)result.add(CropSeeds.create(crop(),genome,scanLevel));
        clear();return result;
    }
    protected void saveCrop(CompoundTag tag){
        tag.putInt("ScanLevel",scanLevel);tag.putInt("Growth",genome.growth());tag.putInt("Gain",genome.gain());tag.putInt("Resistance",genome.resistance());
        tag.putInt("Progress",progress);tag.putInt("Water",water);tag.putInt("Nutrients",nutrients);tag.putInt("WeedEx",weedEx);
    }
    protected void loadCrop(CompoundTag tag){
        genome=new CropGenome(tag.getInt("Growth"),tag.getInt("Gain"),tag.getInt("Resistance"));scanLevel=Math.max(0,Math.min(4,tag.getInt("ScanLevel")));
        progress=Math.max(0,Math.min(10000,tag.getInt("Progress")));water=Math.max(0,Math.min(WATER_CAP,tag.getInt("Water")));
        nutrients=Math.max(0,Math.min(NUTRIENT_CAP,tag.getInt("Nutrients")));weedEx=Math.max(0,Math.min(WEED_EX_CAP,tag.getInt("WeedEx")));
    }
}
