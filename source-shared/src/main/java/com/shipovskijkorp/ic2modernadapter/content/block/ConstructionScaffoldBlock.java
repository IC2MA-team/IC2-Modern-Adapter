package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacyRecipeRuntime;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Original material upgrade of supported wooden and iron scaffold pillars. */
public class ConstructionScaffoldBlock extends Block {
    public ConstructionScaffoldBlock(Properties properties) {
        super(properties);
    }

    private static final VoxelShape COLLISION = Block.box(0.5, 0, 0.5, 15.5, 16, 15.5);
    private static final VoxelShape SUPPORT = Shapes.or(Block.box(0, 0, 0, 16, 1, 16), Block.box(0, 15, 0, 16, 16, 16));
    private static final Direction[] BRANCHES = {Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST};

    public static int strength(BlockState state) {
        return switch (com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state)) {
            case "reinforced_wood_scaffold", "iron_scaffold" -> 5;
            case "reinforced_iron_scaffold" -> 12;
            default -> 2;
        };
    }

    @Override public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return Shapes.block(); }
    @Override public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) { return COLLISION; }
    @Override public VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) { return SUPPORT; }

    @Override public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (!(entity instanceof LivingEntity living)) return;
        living.fallDistance = 0;
        var motion = living.getDeltaMovement();
        double y = living instanceof Player p && p.isShiftKeyDown() ? (living.isInWater() ? 0.02 : 0.08)
                : living.horizontalCollision ? 0.2 : Math.max(motion.y, -0.07);
        living.setDeltaMovement(Math.max(-0.15, Math.min(0.15, motion.x)), y, Math.max(-0.15, Math.min(0.15, motion.z)));
    }

    private static boolean ground(LevelReader level, BlockPos pos) {
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos)) return false;
        BlockState state = level.getBlockState(pos);
        return !(state.getBlock() instanceof ConstructionScaffoldBlock)
                && (state.getBlock() instanceof ConstructionFoamBlock || state.isCollisionShapeFullBlock(level, pos));
    }

    /** Loaded connected structure. A missing chunk is an unknown support, never a collapse trigger. */
    private record Structure(Map<BlockPos, Integer> strength, boolean unknown) {}
    private static Structure support(LevelReader level, BlockPos origin, BlockState proposed) {
        Map<BlockPos, BlockState> members = new HashMap<>();
        Map<BlockPos, Integer> result = new HashMap<>();
        ArrayDeque<BlockPos> scan = new ArrayDeque<>();
        boolean unknown = false;
        members.put(origin, proposed); scan.add(origin);
        while (!scan.isEmpty()) {
            BlockPos pos = scan.removeFirst();
            for (Direction side : Direction.values()) {
                BlockPos next = pos.relative(side);
                if (level.isOutsideBuildHeight(next) || members.containsKey(next)) continue;
                if (!level.hasChunkAt(next)) { unknown = true; continue; }
                BlockState state = level.getBlockState(next);
                if (!(state.getBlock() instanceof ConstructionScaffoldBlock)) continue;
                members.put(next, state); scan.addLast(next);
            }
        }
        // Every column directly above ground seeds horizontal/upward support. A reinforced
        // pillar may propagate its extra strength through the regular frames above it.
        ArrayDeque<BlockPos> propagation = new ArrayDeque<>();
        for (BlockPos pos : members.keySet()) {
            if (!ground(level, pos.below())) continue;
            int remaining = 0;
            for (BlockPos up = pos; members.containsKey(up); up = up.above()) {
                int next = Math.max(remaining, strength(members.get(up)));
                if (next > result.getOrDefault(up, -1)) { result.put(up, next); propagation.addLast(up); }
                remaining = next - 1;
            }
        }
        while (!propagation.isEmpty()) {
            BlockPos pos = propagation.removeFirst();
            int next = result.get(pos) - 1;
            if (next < 0) continue;
            for (Direction side : BRANCHES) {
                BlockPos adjacent = pos.relative(side);
                if (!members.containsKey(adjacent) || result.getOrDefault(adjacent, -1) >= next) continue;
                result.put(adjacent, next); propagation.addLast(adjacent);
            }
        }
        for (BlockPos pos : members.keySet()) result.putIfAbsent(pos, -1);
        return new Structure(result, unknown);
    }

    @Override public boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Structure structure = support(level, pos, state);
        return structure.unknown() || structure.strength().getOrDefault(pos, -1) >= 0;
    }
    @Override public void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos from, boolean moved) {
        super.neighborChanged(state, level, pos, block, from, moved);
        if (!level.isClientSide()) level.scheduleTick(pos, this, 1);
    }
    @Override public void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) { checkSupport(state, level, pos); }
    @Override public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (random.nextInt(8) == 0) checkSupport(state, level, pos);
    }
    private static void checkSupport(BlockState state, ServerLevel level, BlockPos pos) {
        Structure structure = support(level, pos, state);
        if (structure.unknown()) return;
        for (var entry : structure.strength().entrySet()) {
            if (entry.getValue() < 0 && level.getBlockState(entry.getKey()).getBlock() instanceof ConstructionScaffoldBlock)
                level.destroyBlock(entry.getKey(), true);
        }
    }

    @Override public void attack(BlockState state, Level level, BlockPos pos, Player player) {
        ItemStack held = player.getMainHandItem();
        if (level.isClientSide() || player.isSpectator() || !player.mayBuild() || player.isShiftKeyDown()
                || !(held.getItem() instanceof net.minecraft.world.item.BlockItem item)
                || !(item.getBlock() instanceof ConstructionScaffoldBlock)) return;
        BlockPos top = pos;
        while (!level.isOutsideBuildHeight(top.above()) && level.hasChunkAt(top.above())
                && level.getBlockState(top.above()).getBlock() instanceof ConstructionScaffoldBlock) top = top.above();
        BlockPos next = top.above();
        if (level.isOutsideBuildHeight(next) || !level.hasChunkAt(next) || !level.mayInteract(player, top)
                || !level.mayInteract(player, next) || !player.mayUseItemAt(next, Direction.UP, held)
                || !level.getBlockState(next).canBeReplaced()) return;
        var hit = new net.minecraft.world.phys.BlockHitResult(
                net.minecraft.world.phys.Vec3.atCenterOf(top).add(0, 0.5, 0), Direction.UP, top, false);
        int count = held.getCount();
        held.useOn(new net.minecraft.world.item.context.UseOnContext(player, net.minecraft.world.InteractionHand.MAIN_HAND, hit));
        if (player.getAbilities().instabuild) held.setCount(count);
    }

    protected boolean tryReinforce(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        if (player.isSpectator() || !player.mayBuild() || player.isShiftKeyDown() || stack.isEmpty() || !level.mayInteract(player, pos)) return false;
        String path = com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state);
        int cost;
        String output;
        if ("wood_scaffold".equals(path) && LegacyRecipeRuntime.matchesIngredient("ore:stickWood", stack)) {
            cost = 2;
            output = "reinforced_wood_scaffold";
        } else if ("iron_scaffold".equals(path) && "iron_fence".equals(IC2Stacks.path(stack))) {
            cost = 1;
            output = "reinforced_iron_scaffold";
        } else return false;
        if (stack.getCount() < cost) return false;
        BlockPos below = pos.below();
        while (!level.isOutsideBuildHeight(below) && level.getBlockState(below).getBlock() instanceof ConstructionScaffoldBlock) below = below.below();
        if (!ground(level, below)) return false;
        if (level.isClientSide()) return true;
        if (!level.setBlock(pos, ConstructionFoamBlock.stateFor(output), Block.UPDATE_ALL)) return false;
        if (!player.getAbilities().instabuild) stack.shrink(cost);
        return true;
    }
}
