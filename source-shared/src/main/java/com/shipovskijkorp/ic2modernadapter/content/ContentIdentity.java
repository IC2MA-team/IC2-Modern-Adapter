package com.shipovskijkorp.ic2modernadapter.content;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;

/** Resolves native registry paths, never the source archive's legacy identity. */
public final class ContentIdentity {
    public static String itemPath(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return "";
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && NativeContent.NAMESPACE.equals(id.getNamespace()) ? id.getPath() : "";
    }
    public static String blockPath(BlockState state) {
        if (state == null) return "";
        // Placement/lighting may query a machine state before the loader has bound its registry name.
        if (state.getBlock() instanceof com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock block) return java.util.Objects.requireNonNullElse(block.contentPath(), "");
        var id = BuiltInRegistries.BLOCK.getKey(state.getBlock());
        return id != null && NativeContent.NAMESPACE.equals(id.getNamespace()) ? id.getPath() : "";
    }
    private ContentIdentity() {}
}
