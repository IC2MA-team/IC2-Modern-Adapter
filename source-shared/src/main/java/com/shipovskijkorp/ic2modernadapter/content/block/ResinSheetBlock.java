package com.shipovskijkorp.ic2modernadapter.content.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/** A 2/16-high non-colliding resin coating that dampens movement. */
public final class ResinSheetBlock extends Block {
    private static final VoxelShape SHAPE = Block.box(0,0,0,16,2,16);
    public ResinSheetBlock(Properties properties) { super(properties); }
    @Override public VoxelShape getShape(BlockState state,BlockGetter level,BlockPos pos,CollisionContext context) { return SHAPE; }
    @Override public boolean canSurvive(BlockState state,LevelReader level,BlockPos pos) {
        return level.getBlockState(pos.below()).isRedstoneConductor(level,pos.below());
    }
    @Override public BlockState updateShape(BlockState state,Direction direction,BlockState neighbor,LevelAccessor level,BlockPos pos,BlockPos neighborPos) {
        if (direction == Direction.DOWN && !canSurvive(state,level,pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
    @Override public void entityInside(BlockState state,Level level,BlockPos pos,Entity entity) {
        entity.fallDistance *= 0.75F;
        entity.setDeltaMovement(entity.getDeltaMovement().multiply(0.6,0.85,0.6));
    }
}
