package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.FoamPackItem;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

/** Forge 47 construction foam tank capability. */
public final class ForgeFoamPackItem extends FoamPackItem {
    public ForgeFoamPackItem(Properties properties) { super(properties); }
    @Override public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
        return new ICapabilityProvider() {
            @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
                if (cap != ForgeCapabilities.FLUID_HANDLER_ITEM || stack.getCount() != 1) return LazyOptional.empty();
                return LazyOptional.of(() -> new ForgeFluidCellItemHandler(stack)).cast();
            }
        };
    }
}
