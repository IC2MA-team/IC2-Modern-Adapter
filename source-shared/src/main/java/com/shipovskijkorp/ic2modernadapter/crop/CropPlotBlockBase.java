package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.List;
import java.util.Random;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public abstract class CropPlotBlockBase extends Block implements EntityBlock {
    public static final IntegerProperty KIND=IntegerProperty.create("kind",0,CropKind.values().length-1);
    public static final IntegerProperty AGE=IntegerProperty.create("age",0,7);
    public static final BooleanProperty CROSSED=BooleanProperty.create("crossed");
    protected CropPlotBlockBase(Properties properties){
        super(properties.lightLevel(CropPlotBlockBase::emittedLight));
        registerDefaultState(stateDefinition.any().setValue(KIND,0).setValue(AGE,0).setValue(CROSSED,false));
    }
    private static boolean matureRedwheat(BlockState s){return s.getValue(KIND)==CropKind.REDWHEAT.ordinal()&&s.getValue(AGE)==7;}
    public static int emittedLight(BlockState s){return matureRedwheat(s)?7:0;}
    @Override public boolean isSignalSource(BlockState s){return matureRedwheat(s);}
    @Override public int getSignal(BlockState s,BlockGetter world,BlockPos pos,net.minecraft.core.Direction side){return matureRedwheat(s)?15:0;}
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block,BlockState> builder){builder.add(KIND,AGE,CROSSED);}
    @Override public boolean canSurvive(BlockState s,LevelReader l,BlockPos p){return l.getBlockState(p.below()).is(Blocks.FARMLAND);}
    @Override public void neighborChanged(BlockState s,Level l,BlockPos p,Block b,BlockPos source,boolean moved){
        if(!l.isClientSide()&&!canSurvive(s,l,p))l.destroyBlock(p,true);
    }
    @Override public VoxelShape getShape(BlockState s,BlockGetter l,BlockPos p,CollisionContext c){return box(0,0,0,16,12,16);}
    @Override public void entityInside(BlockState state,Level level,BlockPos pos,net.minecraft.world.entity.Entity entity){
        if(!level.isClientSide()&&entity instanceof net.minecraft.world.entity.LivingEntity living&&level.getBlockEntity(pos) instanceof CropPlotEntityBase crop)crop.contact(living);
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state){return new CropPlotEntity(pos,state);}
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level,BlockState state,BlockEntityType<T> type){
        return level.isClientSide()?null:(world,pos,current,entity)->{if(entity instanceof CropPlotEntityBase crop)crop.tick();};
    }
    @Override public List<ItemStack> getDrops(BlockState state,LootParams.Builder params){
        var entity=params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        return entity instanceof CropPlotEntityBase crop?crop.uprootDrops(new Random(params.getLevel().random.nextLong())):
                List.of(CropSeeds.item("ic2ma:crop_stick",state.getValue(CROSSED)?2:1));
    }
    protected boolean interact(Level level,BlockPos pos,Player user,InteractionHand hand){
        ItemStack stack=user.getItemInHand(hand);
        String path=IC2Stacks.path(stack);
        // Clients use synchronized state to acknowledge handled actions, without mutating inventory.
        BlockState state=level.getBlockState(pos);
        CropKind kind=CropKind.byIndex(state.getValue(KIND));
        var seed=CropSeeds.read(stack);
        var vanilla=CropSeeds.vanilla(stack);
        boolean empty=kind==CropKind.EMPTY&&!state.getValue(CROSSED);
        boolean recognized=path.equals("crop_stick")||path.equals("crop_seed_bag")||path.equals("cropnalyzer")||
                path.equals("weeding_trowel")||path.equals("fertilizer")||path.equals("hydration_cell")||path.equals("weed_ex_cell")||
                stack.is(Items.WATER_BUCKET)||com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.isFluidCell(stack)||vanilla!=CropKind.EMPTY||stack.isEmpty();
        if(!recognized&&kind==CropKind.EMPTY)return false;
        if(level.isClientSide())return true;
        if(!user.mayBuild()||!(level.getBlockEntity(pos) instanceof CropPlotEntityBase crop))return true;
        if(path.equals("crop_stick")){if(crop.cross())consume(user,stack);return true;}
        if(path.equals("cropnalyzer")){
            if(!user.isShiftKeyDown()&&kind!=CropKind.EMPTY&&CropAnalyzerItem.charge(stack,user,900)){
                user.displayClientMessage(Component.translatable("ic2ma.crop.field_report",CropSeeds.name(kind),CropTraits.discoveredBy(kind),crop.age(),kind.stages),false);
                user.displayClientMessage(Component.translatable("ic2ma.crop.field_resources",crop.storedNutrients(),crop.storedWater(),crop.storedWeedEx(),crop.growthProgress()),false);
                user.getInventory().setChanged();
            }return true;
        }
        if(path.equals("weeding_trowel")){
            if(kind==CropKind.WEED){
                int size=crop.age();crop.clear();Block.popResource(level,pos,CropSeeds.item("ic2ma:weed",size));
            }return true;
        }
        if(path.equals("fertilizer")){if(crop.fertilize())consume(user,stack);return true;}
        if(com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.isFluidCell(stack)){
            var fluid=com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.read(stack).fluid();
            var weed=com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries.fluid("weed_ex").get();
            boolean weeding=fluid==weed;
            if(weeding||fluid==net.minecraft.world.level.material.Fluids.WATER){
                int max=weeding?crop.weedExNeeded(true):crop.waterNeeded();
                var result=com.shipovskijkorp.ic2modernadapter.fluid.FluidCellHandlerLogic.drain(stack.copyWithCount(1),fluid,max);
                if(result.amountMillibuckets()>0){
                    if(weeding)crop.applyWeedEx(result.amountMillibuckets(),true);else crop.irrigate(result.amountMillibuckets());
                    if(!user.getAbilities().instabuild){consume(user,stack);give(user,hand,stack,result.container());}
                }
            }return true;
        }
        if(path.equals("hydration_cell")||stack.is(Items.WATER_BUCKET)){
            if(crop.irrigate(200)>0){if(!user.getAbilities().instabuild){consume(user,stack);give(user,hand,stack,path.equals("hydration_cell")?IC2Stacks.create("empty_cell"):new ItemStack(Items.BUCKET));}}
            return true;
        }
        if(path.equals("weed_ex_cell")){
            if(crop.applyWeedEx(100,true)>0){if(!user.getAbilities().instabuild){consume(user,stack);give(user,hand,stack,IC2Stacks.create("empty_cell"));}}
            return true;
        }
        if(empty&&seed!=null){if(crop.plant(seed.kind(),seed.genome(),seed.scan()))consume(user,stack);return true;}
        if(empty&&vanilla!=CropKind.EMPTY){if(crop.plant(vanilla,vanilla.seedGenome(),0,vanilla.seedAge()))consume(user,stack);return true;}
        if(!user.isShiftKeyDown() && crop.contact(user)) return true;
        if(crop.harvestable()){for(var drop:crop.harvest())Block.popResource(level,pos,drop);}
        return true;
    }
    private static void consume(Player user,ItemStack stack){if(!user.getAbilities().instabuild)stack.shrink(1);}
    private static void give(Player player,InteractionHand hand,ItemStack remaining,ItemStack returned){
        if(remaining.isEmpty())player.setItemInHand(hand,returned);else if(!player.addItem(returned))player.drop(returned,false);
    }
}
