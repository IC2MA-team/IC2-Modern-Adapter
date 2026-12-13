package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellInteraction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Universal 1000 mB IC2 fluid cell. All native full-cell IDs share this behaviour. */
public class FluidCellItem extends Item {
    public FluidCellItem(Properties properties) { super(properties); }

    @Override public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null) return InteractionResult.PASS;
        // Unlike a solid-block click, the normal interaction ray excludes water. The
        // original checks the clicked tank first, then traces through fluid sources.
        if (FluidCellInteraction.transferToTank(context)) return InteractionResult.sidedSuccess(context.getLevel().isClientSide);
        BlockHitResult hit = getPlayerPOVHitResult(context.getLevel(), player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResult.PASS;
        return FluidCellInteraction.useInWorld(new UseOnContext(player, context.getHand(), hit));
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) return InteractionResultHolder.pass(player.getItemInHand(hand));
        InteractionResult result = FluidCellInteraction.useInWorld(new UseOnContext(player, hand, hit));
        return new InteractionResultHolder<>(result, player.getItemInHand(hand));
    }

    // Fabric's extension and the Forge-family extensions use stack-aware remainders.
    public ItemStack getRecipeRemainder(ItemStack stack) { return getCraftingRemainingItem(stack); }
    public boolean hasCraftingRemainingItem(ItemStack stack) { return !FluidCellData.read(stack).isEmpty(); }
    public ItemStack getCraftingRemainingItem(ItemStack stack) {
        return hasCraftingRemainingItem(stack) ? FluidCellData.withContents(stack, Fluids.EMPTY, 0) : ItemStack.EMPTY;
    }
}
