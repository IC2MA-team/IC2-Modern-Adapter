package com.shipovskijkorp.ic2modernadapter.scanner;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Native ore tags replace OreDictionary. A scan never requests or generates an unloaded chunk. */
public final class OreScan {
    public record Entry(ItemStack display, int count) {}
    private OreScan() {}

    public static List<Entry> scan(ServerLevel level, BlockPos center, int range) {
        range = Math.max(0, Math.min(12, range));
        Map<Item, Integer> counts = new HashMap<>();
        var pos = new BlockPos.MutableBlockPos();
        int minY = Math.max(level.getMinBuildHeight(), center.getY() - range);
        int maxY = Math.min(level.getMaxBuildHeight() - 1, center.getY() + range);
        // Scan only loaded columns. The limits are inclusive, just like the original cube.
        for (int x = center.getX() - range; x <= center.getX() + range; x++) {
            for (int z = center.getZ() - range; z <= center.getZ() + range; z++) {
                pos.set(x, minY, z);
                if (!level.hasChunkAt(pos)) continue;
                for (int y = minY; y <= maxY; y++) {
                    pos.set(x, y, z);
                    BlockState state = level.getBlockState(pos);
                    if (state.isAir()) continue;
                    ItemStack pick = new ItemStack(state.getBlock());
                    if (!pick.isEmpty() && (valuable(state) || valuable(pick))) {
                        counts.merge(pick.getItem(), 1, Integer::sum);
                        continue;
                    }
                    // A non-ore block can drop a valuable item. No fortune/silk tool is supplied.
                    List<ItemStack> drops = Block.getDrops(state, level, pos, state.hasBlockEntity() ? level.getBlockEntity(pos) : null);
                    if (drops.stream().noneMatch(OreScan::valuable)) continue;
                    for (ItemStack drop : drops) if (!drop.isEmpty()) counts.merge(drop.getItem(), drop.getCount(), Integer::sum);
                }
            }
        }
        List<Entry> results = new ArrayList<>();
        counts.forEach((item, count) -> results.add(new Entry(new ItemStack(item), count)));
        results.sort(Comparator.comparingInt(Entry::count).reversed().thenComparing(e -> BuiltInRegistries.ITEM.getKey(e.display().getItem()).toString()));
        return List.copyOf(results);
    }

    public static boolean valuable(BlockState state) {
        return nativeOre(BuiltInRegistries.BLOCK.getKey(state.getBlock())) || state.getTags().anyMatch(tag -> oreTag(tag.location()));
    }
    public static boolean valuable(ItemStack stack) {
        return !stack.isEmpty() && (stack.getItem() instanceof BlockItem && nativeOre(BuiltInRegistries.ITEM.getKey(stack.getItem()))
                || stack.getTags().anyMatch(tag -> oreTag(tag.location())));
    }
    private static boolean nativeOre(ResourceLocation id) {
        if (id == null) return false;
        String path = id.getPath();
        return (id.getNamespace().equals("minecraft") || id.getNamespace().equals("ic2ma"))
                && (path.endsWith("_ore") || path.equals("ancient_debris"));
    }
    private static boolean oreTag(ResourceLocation tag) {
        String ns = tag.getNamespace(), path = tag.getPath();
        if (ns.equals("ic2ma") && path.equals("scanner_valuable")) return true;
        return (ns.equals("c") || ns.equals("forge") || ns.equals("ic2ma")) && (path.equals("ores") || path.startsWith("ores/"))
                || ns.equals("minecraft") && (path.equals("ores") || path.endsWith("_ores"));
    }
}
