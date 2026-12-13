package com.shipovskijkorp.ic2modernadapter.explosive;

import com.shipovskijkorp.ic2modernadapter.boat.VehicleExplosivePlatform;
import com.shipovskijkorp.ic2modernadapter.config.GeneralConfig;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;

public abstract class ExplosiveBlockBase extends MachineFacingBlock implements EntityBlock {
    protected final ExplosiveKind kind;
    protected ExplosiveBlockBase(Properties properties,ExplosiveKind kind) { super(properties,kind.id);this.kind=kind; }
    public ExplosiveKind kind() { return kind; }
    // Both original IC2 explosive blocks support horizontal facings only.
    @Override public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING,context.getHorizontalDirection().getOpposite())
                .setValue(ACTIVE,false);
    }
    @Override public BlockEntity newBlockEntity(BlockPos pos,BlockState state) {
        return kind==ExplosiveKind.NUKE?new NukeBlockEntity(pos,state):new ItntBlockEntity(pos,state);
    }
    @Override public List<ItemStack> getDrops(BlockState state,LootParams.Builder params) { return List.of(IC2Stacks.create(kind.id)); }
    @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;
        return (world, pos, tickState, entity) -> {
            if (entity instanceof ExplosiveBlockEntityBase explosive) explosive.initialRedstoneTick();
        };
    }
    @Override public void onPlace(BlockState state,Level level,BlockPos pos,BlockState old,boolean moved) {
        super.onPlace(state,level,pos,old,moved);
        if (!old.is(this)) updateRedstone(level, pos);
    }
    @Override public void neighborChanged(BlockState state,Level level,BlockPos pos,Block neighbor,BlockPos from,boolean moved) {
        super.neighborChanged(state,level,pos,neighbor,from,moved);
        updateRedstone(level, pos);
    }
    private static void updateRedstone(Level level, BlockPos pos) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof ExplosiveBlockEntityBase explosive) {
            explosive.refreshRedstone();
        }
    }
    @Override public void onProjectileHit(Level level,BlockState state,BlockHitResult hit,Projectile projectile) {
        super.onProjectileHit(level,state,hit,projectile);
        if(projectile instanceof AbstractArrow && projectile.isOnFire() && projectile.mayInteract(level,hit.getBlockPos()))
            ignite(level,hit.getBlockPos(),projectile.getOwner() instanceof LivingEntity living?living:null,false);
    }
    public static boolean chain(Level level,BlockPos pos,Explosion explosion) {
        return level.getBlockState(pos).getBlock() instanceof ExplosiveBlockBase block
                && block.ignite(level,pos,explosion.getIndirectSourceEntity(),true);
    }
    public boolean ignite(Level level, BlockPos pos, LivingEntity owner, boolean shortFuse) {
        if (level.isClientSide() || level.getBlockState(pos).getBlock() != this
                || !(level.getBlockEntity(pos) instanceof ExplosiveBlockEntityBase explosive)
                || !explosive.beginIgnition()) return false;
        try {
            NukeBlockEntityBase nuke = explosive instanceof NukeBlockEntityBase b ? b : null;
            if (kind == ExplosiveKind.NUKE && (nuke == null || !GeneralConfig.bool("protection/enableNuke", true))) return false;
            NukeRules.Charge charge = nuke == null ? new NukeRules.Charge(5.5F, 0) : nuke.charge();
            if (!charge.armed()) return false;
            var entity = VehicleExplosivePlatform.explosiveType(kind).create(level);
            if (entity == null) return false;
            entity.setPos(pos.getX() + .5, pos.getY() + .5, pos.getZ() + .5);
            entity.arm(charge, owner, shortFuse);
            if (!level.addFreshEntity(entity)) return false;
            // A loader's entity-spawn event may have changed the block. Never erase its replacement.
            if (level.getBlockState(pos).getBlock() != this || level.getBlockEntity(pos) != explosive) {
                entity.discard();
                return false;
            }
            ItemStack core = nuke == null ? ItemStack.EMPTY : nuke.inventory().getItem(0).copy();
            ItemStack shell = nuke == null ? ItemStack.EMPTY : nuke.inventory().getItem(1).copy();
            if (nuke != null) nuke.inventory().clearContent();
            if (!level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS)) {
                entity.discard();
                if (nuke != null && level.getBlockEntity(pos) == nuke) {
                    nuke.inventory().setItem(0, core);
                    nuke.inventory().setItem(1, shell);
                }
                return false;
            }
            level.playSound(null, pos, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1, 1);
            return true;
        } finally {
            explosive.endIgnition();
        }
    }
    @Override public void onRemove(BlockState state,Level level,BlockPos pos,BlockState replacement,boolean moved) {
        if(!replacement.is(this) && !level.isClientSide() && level.getBlockEntity(pos) instanceof NukeBlockEntityBase nuke)
            Containers.dropContents(level,pos,nuke.inventory());
        super.onRemove(state,level,pos,replacement,moved);
    }
}
