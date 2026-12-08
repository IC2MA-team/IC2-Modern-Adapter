package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidBlock;
import com.shipovskijkorp.ic2modernadapter.radiation.RadiationDamage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import java.util.List;

/** Legacy thermal thresholds; modern block tags replace the removed Material enum. */
final class ReactorThermalEffects {
    private static final TagKey<Block> MELTS = TagKey.create(Registries.BLOCK,ResourceLocation.tryParse("ic2_modern_adapter:reactor_melts"));
    private static final TagKey<Block> BURNS = TagKey.create(Registries.BLOCK,ResourceLocation.tryParse("ic2_modern_adapter:reactor_burns"));
    private ReactorThermalEffects() {}
    static void apply(ServerLevel level,BlockPos center,int heat,int maxHeat,float modifier) {
        if(heat<4000) return;
        float fraction=heat/(float)maxHeat;
        if(fraction>=.85F&&level.random.nextFloat()<=.2F*modifier) {
            BlockPos p=nearby(level,center);
            BlockState s=level.getBlockState(p);
            if(s.isAir()) level.setBlockAndUpdate(p,Blocks.FIRE.defaultBlockState());
            else if(s.getDestroySpeed(level,p)>=0&&level.getBlockEntity(p)==null)
                level.setBlockAndUpdate(p,s.is(MELTS)||s.is(Blocks.LAVA) ? Blocks.LAVA.defaultBlockState() : Blocks.FIRE.defaultBlockState());
        }
        if(fraction>=.7F) for(LivingEntity e:level.getEntitiesOfClass(LivingEntity.class,new AABB(center).inflate(3))) {
            int damage=(int)(level.random.nextInt(4)*modifier);
            // In IC2 the hull's direct radiation damage is not the inventory radiation effect.
            if(damage>0 && !com.shipovskijkorp.ic2modernadapter.content.item.armor.HazmatSuit.hasCompleteSuit(e))
                e.hurt(RadiationDamage.source(e),damage);
        }
        if(fraction>=.5F&&level.random.nextFloat()<=modifier) {
            BlockPos p=nearby(level,center); BlockState s=level.getBlockState(p);
            if(s.is(Blocks.WATER)||s.getBlock() instanceof Ic2FluidBlock fluid&&fluid.spec().waterLike())
                level.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
            else if(s.hasProperty(BlockStateProperties.WATERLOGGED)&&s.getValue(BlockStateProperties.WATERLOGGED))
                level.setBlockAndUpdate(p,s.setValue(BlockStateProperties.WATERLOGGED,false));
        }
        if(fraction>=.4F&&level.random.nextFloat()<=modifier) {
            BlockPos p=nearby(level,center); BlockState s=level.getBlockState(p);
            if(s.is(BURNS)&&level.getBlockEntity(p)==null&&s.getDestroySpeed(level,p)>=0)
                level.setBlockAndUpdate(p,Blocks.FIRE.defaultBlockState());
        }
    }
    private static BlockPos nearby(ServerLevel level,BlockPos center) {
        BlockPos p;
        do { p=center.offset(level.random.nextInt(5)-2,level.random.nextInt(5)-2,level.random.nextInt(5)-2); } while(p.equals(center));
        return p;
    }
    static void particles(ServerLevel level,BlockPos core,List<BlockPos> chambers,int heat) {
        int scale=heat/1000;
        if(scale<=0) return;
        puffs(level,core,scale);
        for(BlockPos chamber:chambers) puffs(level,chamber,scale);
    }
    private static void puffs(ServerLevel level,BlockPos pos,int scale) {
        if(level.random.nextInt(8)!=0) return;
        int smoke=level.random.nextInt(scale);
        int fire=smoke-level.random.nextInt(4)-3;
        // Batch packets instead of sending a separate network packet per particle.
        if(smoke>0) level.sendParticles(ParticleTypes.SMOKE,pos.getX()+.5,pos.getY()+.95,pos.getZ()+.5,smoke,.22,0,.22,0);
        if(fire>0) level.sendParticles(ParticleTypes.FLAME,pos.getX()+.5,pos.getY()+1,pos.getZ()+.5,fire,.22,0,.22,0);
    }
}
