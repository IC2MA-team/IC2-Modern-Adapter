package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import java.util.function.Function;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

/** IC2 hazmat piece. A complete helmet/chest/legs/rubber-boots suit blocks inventory radiation. */
public final class HazmatArmorItem extends TranslatedArmorItem {
    public HazmatArmorItem(String itemPath, Holder<ArmorMaterial> material, Type type,
            Properties properties, Function<ItemStack, String> variantResolver) {
        super(itemPath, material, type, properties, variantResolver);
    }

}
