package com.shipovskijkorp.ic2modernadapter.laser;

import com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform;
import com.shipovskijkorp.ic2modernadapter.furnace.SmeltingRecipeSupport;
import com.shipovskijkorp.ic2modernadapter.reactor.ReactorMeltdown;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TntBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** A transient, non-gravitating projectile. Only the server changes the world and shot budget. */
public abstract class LaserBoltBase extends Projectile {
    private float range, power;
    private int blocks;
    private boolean explosive, smelt;

    protected LaserBoltBase(EntityType<? extends Projectile> type, Level level) { super(type, level); }
    public final void launch(ServerPlayer owner, LaserMode mode, Vec3 start, Vec3 direction) {
        setOwner(owner); setPos(start.x, start.y, start.z);
        shoot(direction.x, direction.y, direction.z, 1, 0);
        range = mode.range; power = mode.power; blocks = mode.blocks;
        explosive = mode == LaserMode.EXPLOSIVE; smelt = mode == LaserMode.SUPER_HEAT;
    }

    @Override public void tick() {
        super.tick();
        Vec3 start = position(), motion = getDeltaMovement(), end = start.add(motion);
        if (level().isClientSide()) {
            setPos(end.x, end.y, end.z);
            return;
        }
        if (!(level() instanceof ServerLevel world) || !(getOwner() instanceof ServerPlayer owner)
                || owner.isRemoved() || owner.level() != world || owner.isSpectator()
                || tickCount > 256 || !loadedSegment(world, start, end)) {
            discard(); return;
        }
        if (range < 1 || power <= 0 || blocks <= 0) {
            if (explosive) ReactorMeltdown.laserBurst(world, start, this, owner);
            discard(); return;
        }
        BlockHitResult block = world.clip(new ClipContext(start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
        Vec3 limit = block.getType() == HitResult.Type.MISS ? end : block.getLocation();
        var entity = ProjectileUtil.getEntityHitResult(world, this, start, limit, getBoundingBox().expandTowards(motion).inflate(1),
                e -> e.isAlive() && e.isPickable() && !e.isSpectator() && (e != owner || tickCount >= 5)
                        && (!(e instanceof Player target) || target == owner || owner.canHarmPlayer(target)));
        if (entity != null || block.getType() != HitResult.Type.MISS) {
            if (explosive) {
                ReactorMeltdown.laserBurst(world, start, this, owner); discard(); return;
            }
            if (entity != null) {
                hitEntity(world, owner, entity.getEntity()); discard(); return;
            }
            if (!hitBlock(world, owner, block)) power -= .5F;
        } else power -= .5F;
        if (isRemoved()) return;
        setPos(end.x, end.y, end.z);
        range -= (float)motion.length();
        if (world.getFluidState(BlockPos.containing(end.x, end.y, end.z)).is(FluidTags.WATER)) discard();
    }

    private static boolean loadedSegment(ServerLevel world, Vec3 start, Vec3 end) {
        // A diagonal can cross a third chunk even when both endpoint chunks are loaded.
        for (double x : new double[]{start.x, end.x}) for (double z : new double[]{start.z, end.z}) {
            BlockPos p = BlockPos.containing(x, start.y, z);
            if (!world.hasChunkAt(p) || !world.getWorldBorder().isWithinBounds(p)) return false;
        }
        return !world.isOutsideBuildHeight(BlockPos.containing(start.x, start.y, start.z))
                && !world.isOutsideBuildHeight(BlockPos.containing(end.x, end.y, end.z));
    }

    private void hitEntity(ServerLevel world, ServerPlayer owner, Entity target) {
        int damage = (int)power;
        if (damage > 0 && target.hurt(new DamageSource(world.registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                .getHolderOrThrow(DamageTypes.ARROW), this, owner), damage))
            target.setRemainingFireTicks(Math.max(target.getRemainingFireTicks(), damage * (smelt ? 40 : 20)));
    }

    private boolean hitBlock(ServerLevel world, ServerPlayer owner, BlockHitResult hit) {
        BlockPos pos = hit.getBlockPos();
        BlockState state = world.getBlockState(pos);
        if (state.isAir()) return false;
        if (state.is(Blocks.GLASS) || state.is(Blocks.GLASS_PANE)
                || "reinforced_glass".equals(com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state))) return false;
        if (!owner.mayBuild() || !world.mayInteract(owner, pos)
                || !owner.mayUseItemAt(pos, hit.getDirection(), IC2Stacks.create("mining_laser"))
                || !ToolInteractionPlatform.mayBreak(owner, pos, state)) { discard(); return true; }
        // A protection hook may have replaced the block. Never mine the replacement in this shot.
        if (world.getBlockState(pos) != state) { discard(); return true; }
        float hardness = state.getDestroySpeed(world, pos);
        if (hardness < 0) { discard(); return true; }
        power -= hardness / 1.5F;
        if (power < 0) return true;

        boolean dropsEnabled = world.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS);
        List<ItemStack> drops = dropsEnabled ? Block.getDrops(state, world, pos, world.getBlockEntity(pos), owner, ItemStack.EMPTY) : List.of();
        List<ItemStack> cooked = new ArrayList<>();
        boolean wood = smelt && wooden(state);
        boolean tnt = state.getBlock() instanceof TntBlock;
        if (smelt && !wood && !tnt && dropsEnabled) for (ItemStack drop : drops) {
            var recipe = SmeltingRecipeSupport.find(world, drop);
            if (recipe != null && !recipe.isEmpty()) {
                int remaining = recipe.output().getCount() * drop.getCount();
                while (remaining > 0) {
                    ItemStack output = recipe.output().copy();
                    int count = Math.min(remaining, output.getMaxStackSize()); output.setCount(count);
                    cooked.add(output); remaining -= count;
                }
            }
        }
        if (!world.removeBlock(pos, false)) { discard(); return true; }
        if (tnt) {
            // Use the ordinary TNT callback; it owns fuse creation and player attribution.
            state.getBlock().wasExploded(world, pos, new Explosion(world, this, pos.getX()+.5, pos.getY()+.5,
                    pos.getZ()+.5, 1F, false, Explosion.BlockInteraction.DESTROY, new ArrayList<>()));
        } else if (!cooked.isEmpty()) {
            for (ItemStack result : cooked) placeOrDrop(world, pos, result);
            power = 0;
        } else if (!wood) {
            for (ItemStack drop : drops) {
                // The old drop chance is applied to individual units, not to the whole stack.
                int count = 0;
                for (int i = 0; i < drop.getCount(); i++) if (world.random.nextFloat() <= .9F) count++;
                if (count > 0) Block.popResource(world, pos, drop.copyWithCount(count));
            }
        }
        if (world.random.nextInt(10) == 0 && state.ignitedByLava() && world.isEmptyBlock(pos)) {
            BlockState fire = Blocks.FIRE.defaultBlockState();
            if (fire.canSurvive(world, pos)) world.setBlockAndUpdate(pos, fire);
        }
        --blocks;
        return true;
    }

    private static boolean wooden(BlockState state) {
        return state.is(BlockTags.LOGS) || state.is(BlockTags.PLANKS) || state.is(BlockTags.WOODEN_SLABS)
                || state.is(BlockTags.WOODEN_STAIRS) || state.is(BlockTags.WOODEN_FENCES) || state.is(BlockTags.WOODEN_DOORS)
                || state.is(BlockTags.WOODEN_TRAPDOORS) || state.is(BlockTags.WOODEN_BUTTONS) || state.is(BlockTags.WOODEN_PRESSURE_PLATES)
                || state.getSoundType() == SoundType.WOOD;
    }
    private static void placeOrDrop(ServerLevel world, BlockPos pos, ItemStack stack) {
        if (stack.getItem() instanceof BlockItem item && world.isEmptyBlock(pos)) {
            BlockState placed = item.getBlock().defaultBlockState();
            if (placed.canSurvive(world, pos) && world.setBlockAndUpdate(pos, placed)) stack.shrink(1);
        }
        if (!stack.isEmpty()) Block.popResource(world, pos, stack);
    }
}
