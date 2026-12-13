package com.shipovskijkorp.ic2modernadapter.content.item;

import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Shared weighted drop table for Scrap Boxes. */
public final class ScrapBoxDrops {
    public record Entry(String itemId, float weight) { }

    private static final List<Entry> ENTRIES = List.of(
            new Entry("minecraft:wooden_hoe", 5.01f),
            new Entry("minecraft:dirt", 5.0f),
            new Entry("minecraft:stick", 4.0f),
            new Entry("minecraft:grass_block", 3.0f),
            new Entry("minecraft:gravel", 3.0f),
            new Entry("minecraft:netherrack", 2.0f),
            new Entry("minecraft:rotten_flesh", 2.0f),
            new Entry("minecraft:apple", 1.5f),
            new Entry("minecraft:bread", 1.5f),
            new Entry("ic2ma:filled_tin_can", 1.5f),
            new Entry("minecraft:wooden_sword", 1.0f),
            new Entry("minecraft:wooden_shovel", 1.0f),
            new Entry("minecraft:wooden_pickaxe", 1.0f),
            new Entry("minecraft:soul_sand", 1.0f),
            new Entry("minecraft:oak_sign", 1.0f),
            new Entry("minecraft:leather", 1.0f),
            new Entry("minecraft:feather", 1.0f),
            new Entry("minecraft:bone", 1.0f),
            new Entry("minecraft:cooked_porkchop", 0.9f),
            new Entry("minecraft:cooked_beef", 0.9f),
            new Entry("minecraft:pumpkin", 0.9f),
            new Entry("minecraft:cooked_chicken", 0.9f),
            new Entry("minecraft:minecart", 0.01f),
            new Entry("minecraft:redstone", 0.9f),
            new Entry("ic2ma:rubber", 0.8f),
            new Entry("minecraft:glowstone_dust", 0.8f),
            new Entry("ic2ma:coal_dust", 0.8f),
            new Entry("ic2ma:copper_dust", 0.8f),
            new Entry("ic2ma:tin_dust", 0.8f),
            new Entry("ic2ma:iron_dust", 0.7f),
            new Entry("ic2ma:gold_dust", 0.7f),
            new Entry("minecraft:slime_ball", 0.6f),
            new Entry("minecraft:iron_ore", 0.5f),
            new Entry("minecraft:golden_helmet", 0.01f),
            new Entry("minecraft:gold_ore", 0.5f),
            new Entry("minecraft:cake", 0.5f),
            new Entry("minecraft:diamond", 0.1f),
            new Entry("minecraft:emerald", 0.05f),
            new Entry("minecraft:ender_pearl", 0.08f),
            new Entry("minecraft:blaze_rod", 0.04f),
            new Entry("minecraft:egg", 0.8f),
            new Entry("minecraft:copper_ore", 0.7f),
            new Entry("ic2ma:tin_ore", 0.7f)
    );

    private static final float TOTAL_WEIGHT = totalWeight(ENTRIES);

    public static List<Entry> entries() {
        return ENTRIES;
    }

    public static float totalWeight() {
        return TOTAL_WEIGHT;
    }

    public static ItemStack randomDrop(RandomSource random) {
        if (ENTRIES.isEmpty() || TOTAL_WEIGHT <= 0.0f) {
            return ItemStack.EMPTY;
        }
        float value = random.nextFloat() * TOTAL_WEIGHT;
        float accumulated = 0.0f;
        for (Entry entry : ENTRIES) {
            accumulated += entry.weight();
            if (value < accumulated) {
                return stack(entry.itemId());
            }
        }
        return stack(ENTRIES.get(ENTRIES.size() - 1).itemId());
    }

    public static ItemStack stack(String itemId) {
        ResourceLocation id = ResourceLocation.tryParse(itemId);
        if (id == null) {
            return ItemStack.EMPTY;
        }
        Registry<Item> registry = BuiltInRegistries.ITEM;
        Item item = registry.get(id);
        return item == null || item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    private static float totalWeight(List<Entry> entries) {
        float total = 0.0f;
        for (Entry entry : entries) {
            if (entry.weight() > 0.0f) {
                total += entry.weight();
            }
        }
        return total;
    }

    private ScrapBoxDrops() {
    }
}
