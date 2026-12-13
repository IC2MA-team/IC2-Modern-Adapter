package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** Thin rubber trampoline or wool platform, rather than a full cube. */
public final class ElasticSheetBlock extends Block {
    private static final VoxelShape OUTLINE = box(0,0,0,16,2,16);
    private final boolean rubber;
    public ElasticSheetBlock(Properties properties, boolean rubber) { super(properties); this.rubber = rubber; }
    public boolean rubber() { return rubber; }
    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return OUTLINE; }
    @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
        if (!rubber && ctx instanceof EntityCollisionContext collision && collision.getEntity() instanceof Player p
                && SheetRules.woolPassThrough(p.isShiftKeyDown(), p.getY(), pos.getY()+0.125, p.maxUpStep())) return Shapes.empty();
        return OUTLINE;
    }
    private static boolean solid(BlockGetter level, BlockPos pos) { return level.getBlockState(pos).isRedstoneConductor(level,pos); }
    private static boolean rubberAt(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).getBlock() instanceof ElasticSheetBlock sheet && sheet.rubber;
    }
    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (!rubber || solid(level,pos.below())) return true;
        for (Direction side : Direction.Plane.HORIZONTAL) {
            BlockPos neighbor = pos.relative(side);
            if (rubberAt(level,neighbor) || solid(level,neighbor)) return true;
        }
        return false;
    }
    @Override public BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (!canSurvive(state,level,pos)) return Blocks.AIR.defaultBlockState();
        return super.updateShape(state,direction,neighbor,level,pos,neighborPos);
    }
    private static boolean anchor(BlockGetter level, BlockPos start, Direction dir) {
        for (int i=1;i<=SheetRules.MAX_SPAN_SEARCH;i++) {
            BlockPos pos = start.relative(dir,i);
            if (level instanceof Level world && !world.hasChunkAt(pos)) return false;
            if (solid(level,pos)) return true;
            if (!rubberAt(level,pos)) return false;
            if (solid(level,pos.below())) return true;
        }
        return false;
    }
    private static boolean supportsWeight(BlockGetter level, BlockPos pos) {
        return solid(level,pos.below()) || supportedAxis(level,pos,Direction.WEST,Direction.EAST)
                || supportedAxis(level,pos,Direction.NORTH,Direction.SOUTH);
    }
    private static boolean supportedAxis(BlockGetter level, BlockPos pos, Direction a, Direction b) {
        return anchor(level,pos,a) && anchor(level,pos,b);
    }
    @Override public void stepOn(Level level, BlockPos pos, BlockState state, Entity entity) {
        if (rubber && !level.isClientSide() && entity instanceof LivingEntity && !supportsWeight(level,pos)) {
            level.removeBlock(pos,false);
        }
        super.stepOn(level,pos,state,entity);
    }
    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!rubber) entity.fallDistance *= 0.95F;
        else if (!level.isClientSide() && entity instanceof LivingEntity && !supportsWeight(level,pos)) level.removeBlock(pos,false);
    }
    @Override public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float distance) {
        if (rubber && !solid(level,pos.below())) {
            if (entity instanceof LivingEntity && !supportsWeight(level,pos)) {
                if (!level.isClientSide()) level.removeBlock(pos,false);
                super.fallOn(level,state,pos,entity,distance);
                return;
            }
            if (SheetRules.canBounce(entity.getDeltaMovement().y)) {
                entity.causeFallDamage(distance,0.0F,level.damageSources().fall());
                entity.fallDistance = 0;
                return;
            }
        }
        super.fallOn(level,state,pos,entity,distance);
    }
    @Override public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        // Vanilla calls this on vertical collision; use the actual supporting sheet, not a second impulse in entityInside.
        BlockPos pos = entity.getOnPos();
        if (!rubberAt(level,pos)) pos = BlockPos.containing(entity.getX(),entity.getY()-0.01,entity.getZ());
        var velocity = entity.getDeltaMovement();
        if (!rubber || !rubberAt(level,pos) || solid(level,pos.below()) || !SheetRules.canBounce(velocity.y)
                || (entity instanceof LivingEntity && !supportsWeight(level,pos))) {
            super.updateEntityAfterFallOn(level,entity);
            return;
        }
        boolean jump = entity instanceof Player p && QuantumMotion.jumpHeld(p);
        boolean sneak = entity instanceof Player p && p.isShiftKeyDown();
        entity.fallDistance = 0;
        entity.setDeltaMovement(velocity.x*1.1,SheetRules.bounce(velocity.y,jump,sneak),velocity.z*1.1);
    }
    /** Enables the existing input channel only near a sheet, including while approaching it. */
    public static boolean nearRubber(Player player) {
        if (player.isSpectator() || player.getAbilities().flying || player.getDeltaMovement().y > 0.2) return false;
        if (player.onGround()) return rubberAt(player.level(),player.getOnPos());
        BlockPos pos = player.blockPosition();
        int distance = Math.min(8,Math.max(3,(int)Math.ceil(-player.getDeltaMovement().y)+2));
        for (int i=0;i<=distance;i++) {
            BlockPos check = pos.below(i);
            if (!player.level().hasChunkAt(check)) break;
            if (rubberAt(player.level(),check)) return true;
            if (solid(player.level(),check)) break;
        }
        return false;
    }
}
