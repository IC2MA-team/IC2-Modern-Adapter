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
        event.registerBlockEntity(Capabilities.FluidHandler.BLOCK, IC2ContentRegistries.blockEntityType("fluid_bottler").get(), (be,side) -> be instanceof com.shipovskijkorp.ic2modernadapter.machine.AbstractFluidBottlerBlockEntity b && !b.isRemoved() ? new StorageFluidHandler(b) : null);
        for(String id:new String[]{"canner","ore_washing_plant","blast_furnace","cropmatron"})
            event.registerBlockEntity(Capabilities.FluidHandler.BLOCK,IC2ContentRegistries.blockEntityType(id).get(),(be,side) ->
                    be instanceof com.shipovskijkorp.ic2modernadapter.upgrade.MachineFluidPorts machine && !be.isRemoved() ? new StorageFluidHandler(machine.fluidPorts()) : null);
        for (String id : com.shipovskijkorp.ic2modernadapter.upgrade.MachineAutomation.PROCESSING_IDS)
            event.registerBlockEntity(Capabilities.ItemHandler.BLOCK,IC2ContentRegistries.blockEntityType(id).get(),(be,side) ->
                    be instanceof net.minecraft.world.WorldlyContainer machine && !be.isRemoved()
                    ? new net.neoforged.neoforge.items.wrapper.SidedInvWrapper(machine,side == null ? net.minecraft.core.Direction.DOWN : side) : null);
        for (StorageSpec spec:StorageSpec.values()) {
            if (spec == StorageSpec.PERSONAL_SAFE) continue;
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
