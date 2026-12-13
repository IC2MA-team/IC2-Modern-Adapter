package com.shipovskijkorp.ic2modernadapter.machine;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;

/** A simulated change to a private, single-item copy, with no side effects on the machine. */
public record BottlerTransfer(Fluid fluid, CompoundTag variant, int amount, ItemStack result, boolean finished) { }
