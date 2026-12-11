package com.shipovskijkorp.ic2modernadapter.storage;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraftforge.fluids.FluidUtil;
import net.minecraftforge.common.capabilities.ForgeCapabilities;

public final class StorageAccess {
    private StorageAccess() {}

    public static InteractionResult interact(UseOnContext ctx, StorageEntityBase storage) {
        var held=ctx.getItemInHand().copyWithCount(1);
        if (held.isEmpty() || !held.getCapability(ForgeCapabilities.FLUID_HANDLER_ITEM).isPresent()) return InteractionResult.PASS;
        if (!ctx.getLevel().isClientSide()) FluidUtil.interactWithFluidHandler(ctx.getPlayer(),ctx.getHand(),new StorageFluidHandler(storage));
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide());
    }
}
