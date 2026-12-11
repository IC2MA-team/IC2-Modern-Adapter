package com.shipovskijkorp.ic2modernadapter.storage;

import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;

public final class StorageAccess {
    private StorageAccess() {}
    public static void register(RegisterCapabilitiesEvent event) {
        for (StorageSpec spec:StorageSpec.values()) {
            var type=IC2ContentRegistries.blockEntityType(spec.id).get();
            if (spec.box()) event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,type,(be,side)->
                    be instanceof StorageEntityBase storage && !storage.isRemoved() ? new InvWrapper(storage) : null);
            else event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,type,(be,side)->
                    be instanceof StorageEntityBase storage && !storage.isRemoved() ? new StorageFluidHandler(storage) : null);
        }
    }
    public static InteractionResult interact(UseOnContext ctx, StorageEntityBase storage) {
        var held=ctx.getItemInHand().copyWithCount(1);
        if (held.isEmpty() || held.getCapability(Capabilities.FluidHandler.ITEM) == null) return InteractionResult.PASS;
        if (!ctx.getLevel().isClientSide()) FluidUtil.interactWithFluidHandler(ctx.getPlayer(),ctx.getHand(),new StorageFluidHandler(storage));
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide());
    }
}
