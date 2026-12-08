package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.content.item.RadioactiveItem;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.world.item.ItemStack;

/** A reactor component's wear is stored in the adapter's version-neutral stack data. */
public final class ReactorComponentItem extends RadioactiveItem {
    private final ReactorComponent component;
    public ReactorComponentItem(String path, Properties properties) {
        super(path, properties.stacksTo(ReactorComponent.find(path).stackLimit()), IC2VariantStacks::variantKey);
        component = ReactorComponent.find(path);
    }
    @Override public boolean isBarVisible(ItemStack stack) { return component.capacity() > 0; }
    private float remaining(ItemStack stack) {
        if (component.capacity() <= 0) return 1;
        float fraction = (float) ReactorStacks.damage(stack) / component.capacity();
        return component.kind() == ReactorComponent.Kind.BREEDER ? fraction : 1 - fraction;
    }
    @Override public int getBarWidth(ItemStack stack) { return Math.round(13 * remaining(stack)); }
    @Override public int getBarColor(ItemStack stack) { return net.minecraft.util.Mth.hsvToRgb(remaining(stack) / 3F, 1, 1); }
}
