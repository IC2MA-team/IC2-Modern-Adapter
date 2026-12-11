package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellHandlerLogic;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

/** A click exchanges one universal cell; the remaining stack and all metadata survive. */
final class StorageCellInteraction {
    private StorageCellInteraction() {}
    static boolean transfer(UseOnContext ctx, StorageEntityBase tank) {
        ItemStack held = ctx.getItemInHand();
        ItemStack single = held.copyWithCount(1);
        var contents = FluidCellData.read(single);
        if (!contents.isEmpty()) {
            int moved = tank.fill(contents.fluid(), contents.fluidData(), contents.amountMillibuckets(), true);
            if (moved > 0) {
                var drained = FluidCellHandlerLogic.drain(single, contents.fluid(), contents.fluidData(), moved);
                if (drained.amountMillibuckets() <= 0) return false;
                if (tank.fill(contents.fluid(), contents.fluidData(), drained.amountMillibuckets(), false) != drained.amountMillibuckets()) return false;
                replace(ctx, held, drained.container()); tank.fluidChanged(); return true;
            }
        }
        if (tank.amount() <= 0) return false;
        var fluid = tank.fluid(); var variant = tank.variant();
        var filled = FluidCellHandlerLogic.fill(single, fluid, tank.amount(), variant);
        if (filled.amountMillibuckets() <= 0) return false;
        if (tank.drain(fluid, variant, filled.amountMillibuckets(), false) != filled.amountMillibuckets()) return false;
        replace(ctx, held, filled.container()); tank.fluidChanged(); return true;
    }
    private static void replace(UseOnContext ctx, ItemStack held, ItemStack output) {
        var player=ctx.getPlayer();
        if (held.getCount()==1) player.setItemInHand(ctx.getHand(),output);
        else {
            held.shrink(1);
            if (!player.getInventory().add(output)) player.drop(output,false);
        }
        player.getInventory().setChanged();
    }
}
