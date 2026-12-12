package com.shipovskijkorp.ic2modernadapter.upgrade;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;

/** Serialization stays in the corresponding Minecraft source family. */
final class FilterStackCodec {
    private FilterStackCodec(){}
    static void load(CompoundTag tag,NonNullList<ItemStack> items,HolderLookup.Provider registries){ContainerHelper.loadAllItems(tag,items,registries);}
    static void save(CompoundTag tag,NonNullList<ItemStack> items,HolderLookup.Provider registries){ContainerHelper.saveAllItems(tag,items,registries);}
    static Tag encode(ItemStack stack,HolderLookup.Provider registries){return stack.copyWithCount(1).save(registries);}
}
