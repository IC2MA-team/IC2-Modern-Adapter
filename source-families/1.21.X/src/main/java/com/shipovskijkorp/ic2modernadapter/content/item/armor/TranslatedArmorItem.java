package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import java.util.Objects;
import net.minecraft.core.Holder;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;

public class TranslatedArmorItem extends ArmorItem {
    private final String itemPath;

    public TranslatedArmorItem(String itemPath, Holder<ArmorMaterial> material, Type type,
            Properties properties) {
        super(material, type, properties);
        this.itemPath = Objects.requireNonNull(itemPath, "itemPath");
    }




}
