package com.shipovskijkorp.ic2modernadapter.platform.item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;

public final class PlatformFuel {
    private PlatformFuel() {}
    public static int burnTime(ItemStack stack) { return stack.getBurnTime(RecipeType.SMELTING); }
    public static ItemStack craftingRemainder(ItemStack stack) { return stack.getCraftingRemainingItem(); }
}
