package com.shipovskijkorp.ic2modernadapter.platform.item;
import net.minecraft.world.item.ItemStack;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.fabricmc.fabric.api.registry.FuelRegistry;

public final class PlatformFuel {
    private PlatformFuel() {}
    public static int burnTime(ItemStack stack) { Integer burn = FuelRegistry.INSTANCE.get(stack.getItem()); return burn == null ? 0 : burn; }
    public static ItemStack craftingRemainder(ItemStack stack) { return ((FabricItemStack) (Object) stack).getRecipeRemainder(); }
}
