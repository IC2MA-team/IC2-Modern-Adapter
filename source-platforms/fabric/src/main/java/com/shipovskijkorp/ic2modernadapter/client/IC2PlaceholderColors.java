package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.content.OriginalVisualColors;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellColors;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;

/** Client-only tint providers originally registered by IC2 code. */
public final class IC2PlaceholderColors {
    public static void register() {
        ColorProviderRegistry.BLOCK.register(
                (state, level, pos, tintIndex) -> OriginalVisualColors.RUBBER_LEAVES,
                IC2ContentRegistries.block("rubber_leaves").get());
        ColorProviderRegistry.BLOCK.register(
                (state, level, pos, tintIndex) -> OriginalVisualColors.te(
                        com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state)),
                IC2ContentRegistries.blockGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.MACHINE));

        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> OriginalVisualColors.RUBBER_LEAVES,
                IC2ContentRegistries.item("rubber_leaves").get());
        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> OriginalVisualColors.te(IC2Stacks.path(stack)),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.MACHINE));
        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> OriginalVisualColors.pipe(IC2Stacks.path(stack)),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.TRANSPORT_PIPE));
        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> OriginalVisualColors.cover(
                        IC2Stacks.path(stack), tintIndex),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.COVER));
        ColorProviderRegistry.ITEM.register(
                (stack, tintIndex) -> OriginalVisualColors.miscResource(
                        IC2Stacks.path(stack), tintIndex),
                IC2ContentRegistries.itemGroup(com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.MATERIAL));
        ColorProviderRegistry.ITEM.register(
                FluidCellColors::color,
                IC2ContentRegistries.item("filled_fluid_cell").get(),
                IC2ContentRegistries.item("water_fluid_cell").get(),
                IC2ContentRegistries.item("lava_fluid_cell").get());
    }

    private IC2PlaceholderColors() {
    }
}
