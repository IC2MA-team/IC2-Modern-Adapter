package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.content.item.FoamSprayerItem;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.capabilities.Capability;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.common.capabilities.ICapabilityProvider;
import net.minecraftforge.common.util.LazyOptional;

/** Forge 47 construction foam tank capability. */
public final class ForgeFoamSprayerItem extends FoamSprayerItem {
    public ForgeFoamSprayerItem(String path, Properties properties) { super(path, properties); }
    @Override public ICapabilityProvider initCapabilities(ItemStack stack, CompoundTag nbt) {
        return new ICapabilityProvider() {
            @Override public <T> LazyOptional<T> getCapability(Capability<T> cap, Direction side) {
                if (cap != ForgeCapabilities.FLUID_HANDLER_ITEM || stack.getCount() != 1) return LazyOptional.empty();
                return LazyOptional.of(() -> new ForgeFluidCellItemHandler(stack)).cast();
            }
        };
    }
}
