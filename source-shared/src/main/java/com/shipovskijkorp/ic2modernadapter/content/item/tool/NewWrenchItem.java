package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineCarrierBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingRules;
import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.luminator.AbstractLuminatorBlockEntity;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import com.shipovskijkorp.ic2modernadapter.recipe.LegacyRecipeRuntime;
import com.shipovskijkorp.ic2modernadapter.storage.StorageBlock;
import com.shipovskijkorp.ic2modernadapter.storage.StorageSpec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class NewWrenchItem extends LegacyTranslatedItem {
    public static final int MAX_USES = 120;

    public NewWrenchItem(Properties properties) {
        super("wrench_new", properties.durability(MAX_USES));
    }

    public static boolean isMachine(BlockState state) {
        return state.getBlock() instanceof MachineCarrierBlock && PowerUnitSpec.from(state) != PowerUnitSpec.CREATIVE
                || state.getBlock() instanceof StorageBlock storage && storage.spec() != StorageSpec.WOOD_BOX;
    }

    public static boolean showsGrid(BlockState state) {
        if (!isMachine(state)) return false;
        MachineFacingRules rules = MachineFacingRules.forPath(MachineFacingBlock.path(state));
        Direction current = state.getValue(MachineFacingBlock.FACING);
        for (Direction side : Direction.values()) {
            if (side != current && rules.supportsWrench(side)) return true;
        }
        return false;
    }

    public static boolean safelyHarvests(BlockState state, ItemStack tool) {
        return tool != null && !tool.isEmpty() && tool.getItem() instanceof NewWrenchItem && isMachine(state);
    }

    @Override public InteractionResult useOn(UseOnContext ctx) {
        Level level = ctx.getLevel();
        BlockPos pos = ctx.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player player = ctx.getPlayer();
        if (!isMachine(state) || player == null || player.isSpectator()) return InteractionResult.PASS;
        Direction face = ctx.getClickedFace();
        if (!player.mayBuild() || !level.mayInteract(player, pos) || !player.mayUseItemAt(pos, face, ctx.getItemInHand()))
            return InteractionResult.FAIL;
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        var local = ctx.getClickLocation().subtract(pos.getX(), pos.getY(), pos.getZ());
        Direction wanted = WrenchHitGrid.select(face, local.x, local.y, local.z);
        Direction current = state.getValue(MachineFacingBlock.FACING);
        if (current != wanted) {
            if (level.getBlockEntity(pos) instanceof AbstractLuminatorBlockEntity lamp) {
                lamp.toggleRedstone();
            } else if (MachineFacingRules.forPath(MachineFacingBlock.path(state)).supportsWrench(wanted)
                    && level.setBlock(pos, state.setValue(MachineFacingBlock.FACING, wanted), Block.UPDATE_ALL)) {
                EuNetwork.invalidate(level, pos);
            }
        }
        // Even a fixed machine consumes the click; this wrench never dismantles on right click.
        playWrenchSound(level, pos);
        return InteractionResult.CONSUME;
    }

    @Override public boolean isValidRepairItem(ItemStack stack, ItemStack repair) {
        return LegacyRecipeRuntime.matchesIngredient("ore:ingotBronze", repair);
    }

    @Override public float getDestroySpeed(ItemStack stack, BlockState state) { return isMachine(state) ? 6.0F : 1.0F; }
    public boolean isCorrectToolForDrops(BlockState state) { return isMachine(state); }
    public boolean isCorrectToolForDrops(ItemStack stack, BlockState state) { return isMachine(state); }
    @Override public int getEnchantmentValue() { return 14; }

    @Override public boolean mineBlock(ItemStack stack, Level level, BlockState state, BlockPos pos, LivingEntity miner) {
        if (!level.isClientSide() && state.getDestroySpeed(level, pos) != 0.0F) {
            NewWrenchDamage.apply(stack, 1, miner);
            if (isMachine(state)) playWrenchSound(level, pos);
        }
        return true;
    }

    @Override public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        if (!attacker.level().isClientSide()) NewWrenchDamage.apply(stack, 2, attacker);
        return true;
    }

    private static void playWrenchSound(Level level, BlockPos pos) {
        level.playSound(null, pos, SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 0.5F, 1.3F);
    }
}
