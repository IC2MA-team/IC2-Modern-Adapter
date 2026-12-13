package com.shipovskijkorp.ic2modernadapter.platform.item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.ForgeHooks;
import net.minecraft.world.item.crafting.RecipeType;

public final class PlatformFuel {
    private PlatformFuel() {}
    public static int burnTime(ItemStack stack) { return ForgeHooks.getBurnTime(stack, RecipeType.SMELTING); }
    public static ItemStack craftingRemainder(ItemStack stack) { return ForgeHooks.getCraftingRemainingItem(stack); }
}
