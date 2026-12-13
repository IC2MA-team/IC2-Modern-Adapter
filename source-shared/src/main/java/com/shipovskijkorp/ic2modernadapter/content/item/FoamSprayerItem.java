package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.content.block.ConstructionFoamBlock;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.ArrayDeque;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Portable 8-bucket construction foam tank; 100 mB per successful block. */
public class FoamSprayerItem extends LegacyTranslatedItem {
    public static final int CAPACITY = FoamRules.SPRAYER_CAPACITY;
    public static final int PER_BLOCK = FoamRules.COST;
    public static final int NORMAL_LIMIT = 10;

    public FoamSprayerItem(String path, Properties properties) {
        super(path, properties);
    }

    @Override
    public boolean isBarVisible(ItemStack stack) { return true; }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * FoamCharge.get(stack) / CAPACITY);
    }

    @Override
    public int getBarColor(ItemStack stack) { return 0xC0C0C0; }

    public static boolean single(ItemStack stack) { return com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolData.flag(stack, "foamSingle"); }
    public boolean cycleMode(ItemStack stack, Player player) {
        boolean single = !single(stack);
        com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolData.flag(stack, "foamSingle", single);
        player.displayClientMessage(net.minecraft.network.chat.Component.translatable("ic2ma.tooltip.mode", net.minecraft.network.chat.Component.translatable(single ? "ic2ma.foam.single" : "ic2ma.foam.normal")), true);
        return true;
    }
    private enum Target { FREE, SCAFFOLD, CABLE }

    private static boolean tryFillSource(Level level, Player player, ItemStack stack, BlockHitResult hit) {
        if (hit.getType() != HitResult.Type.BLOCK || player.isSpectator() || !player.mayBuild()) return false;
        BlockPos pos = hit.getBlockPos();
        if (!level.hasChunkAt(pos) || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, hit.getDirection(), stack)) return false;
        var fluid = level.getFluidState(pos);
        if (!fluid.isSource() || !(level.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.LiquidBlock)
                || !com.shipovskijkorp.ic2modernadapter.fluid.PortableFluidTank.accepts(stack, fluid.getType())
                || FoamCharge.get(stack) > CAPACITY - 1000) return false;
        if (level.isClientSide()) return true;
        if (!level.setBlock(pos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL)) return false;
        FoamCharge.set(stack, FoamCharge.get(stack) + 1000);
        player.getInventory().setChanged();
        return true;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        return tryFillSource(level, player, stack, hit) ? InteractionResultHolder.sidedSuccess(stack, level.isClientSide()) : InteractionResultHolder.pass(stack);
    }


    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || player.isSpectator() || !player.mayBuild()) return InteractionResult.PASS;
        Level level = context.getLevel();
        ItemStack sprayer = context.getItemInHand();
        BlockHitResult fluidHit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (tryFillSource(level, player, sprayer, fluidHit)) return InteractionResult.sidedSuccess(level.isClientSide());
        int available = FoamCharge.get(sprayer);
        ItemStack pack = player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.CHEST);
        int packed = pack.getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem ? FoamCharge.get(pack) : 0;
        int limit = FoamRules.limit(available, packed, single(sprayer));
        if (limit == 0) return InteractionResult.FAIL;
        BlockPos origin = context.getClickedPos();
        BlockState clicked = level.getBlockState(origin);
        Target target = clicked.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.content.block.ConstructionScaffoldBlock ? Target.SCAFFOLD
                : com.shipovskijkorp.ic2modernadapter.energy.cable.CableBlock.canFoam(clicked) ? Target.CABLE : Target.FREE;
        if (target == Target.FREE) origin = origin.relative(context.getClickedFace());
        if (!canSpray(level, origin, target, player, context)) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        var look = player.getLookAngle();
        Direction excluded = Direction.getNearest((float) look.x, (float) look.y, (float) look.z).getOpposite();
        Set<BlockPos> seen = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        queue.add(origin);
        int placed = 0;
        while (!queue.isEmpty() && placed < limit) {
            BlockPos pos = queue.removeFirst();
            if (!seen.add(pos) || !canSpray(level, pos, target, player, context)) continue;
            BlockState old = level.getBlockState(pos);
            if (target == Target.CABLE) {
                if (!com.shipovskijkorp.ic2modernadapter.energy.cable.CableBlock.applyFoam(level, pos, old)) continue;
                placed++;
                for (Direction side : Direction.values()) if (side != excluded) queue.addLast(pos.relative(side));
                continue;
            }
            boolean scaffold = target == Target.SCAFFOLD;
            String key = scaffold ? com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(old) : null;
            if (scaffold && key.isEmpty()) continue;
            boolean iron = "iron_scaffold".equals(key) || "reinforced_iron_scaffold".equals(key);
            if (!level.setBlock(pos, ConstructionFoamBlock.stateFor(iron ? "reinforced_foam" : "foam"), Block.UPDATE_ALL)) continue;
            if (scaffold && !iron) {
                Block.popResource(level, pos, IC2Stacks.create("wood_scaffold"));
                if ("reinforced_wood_scaffold".equals(key)) {
                    Block.popResource(level, pos, new ItemStack(net.minecraft.world.item.Items.STICK, 2));
                }
            }
            if ("reinforced_iron_scaffold".equals(key)) Block.popResource(level, pos, IC2Stacks.create("iron_fence"));
            placed++;
            for (Direction side : Direction.values()) {
                if (side != excluded) queue.addLast(pos.relative(side));
            }
        }
        if (placed == 0) return InteractionResult.PASS;
        int packUsed = FoamRules.packUse(packed, placed);
        if (packUsed > 0) FoamCharge.set(pack, packed - packUsed);
        FoamCharge.set(sprayer, available - (PER_BLOCK * placed - packUsed));
        player.getInventory().setChanged();
        return InteractionResult.CONSUME;
    }

    private static boolean canSpray(Level level, BlockPos pos, Target target, Player player, UseOnContext context) {
        if (level.isOutsideBuildHeight(pos) || !level.hasChunkAt(pos) || !level.mayInteract(player, pos)
                || !player.mayUseItemAt(pos, context.getClickedFace(), context.getItemInHand())) return false;
        BlockState state = level.getBlockState(pos);
        if (target == Target.CABLE) return com.shipovskijkorp.ic2modernadapter.energy.cable.CableBlock.canFoam(state);
        if (target == Target.SCAFFOLD) return state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.content.block.ConstructionScaffoldBlock;
        return state.isAir() || (state.canBeReplaced() && state.getFluidState().isEmpty() && !state.hasBlockEntity());
    }
}
