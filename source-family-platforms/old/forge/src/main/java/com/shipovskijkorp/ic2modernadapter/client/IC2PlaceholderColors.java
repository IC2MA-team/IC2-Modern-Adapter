package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter;
import com.shipovskijkorp.ic2modernadapter.content.OriginalVisualColors;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellColors;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only tints that were supplied by IC2 code rather than by its resource files. */
@Mod.EventBusSubscriber(
        modid = IC2ModernAdapter.MOD_ID,
        bus = Mod.EventBusSubscriber.Bus.MOD,
        value = Dist.CLIENT)
public final class IC2PlaceholderColors {
    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register(
                (state, level, pos, tintIndex) -> OriginalVisualColors.RUBBER_LEAVES,
                IC2ContentRegistries.block("rubber_leaves").get());
        event.register(
                (state, level, pos, tintIndex) -> OriginalVisualColors.te(
                        com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state)),
                IC2ContentRegistries.blockGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.MACHINE));
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register(
                (stack, tintIndex) -> OriginalVisualColors.RUBBER_LEAVES,
                IC2ContentRegistries.item("rubber_leaves").get());
        event.register(
                (stack, tintIndex) -> OriginalVisualColors.te(IC2Stacks.path(stack)),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.MACHINE));
        event.register(
                (stack, tintIndex) -> OriginalVisualColors.pipe(IC2Stacks.path(stack)),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.TRANSPORT_PIPE));
        event.register(
                (stack, tintIndex) -> OriginalVisualColors.cover(
                        IC2Stacks.path(stack), tintIndex),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.COVER));
        event.register(
                (stack, tintIndex) -> OriginalVisualColors.miscResource(
                        IC2Stacks.path(stack), tintIndex),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.MATERIAL));
        event.register(
                FluidCellColors::color,
                IC2ContentRegistries.item("filled_fluid_cell").get(),
                IC2ContentRegistries.item("water_fluid_cell").get(),
                IC2ContentRegistries.item("lava_fluid_cell").get());
    }

    private IC2PlaceholderColors() {
    }
}
