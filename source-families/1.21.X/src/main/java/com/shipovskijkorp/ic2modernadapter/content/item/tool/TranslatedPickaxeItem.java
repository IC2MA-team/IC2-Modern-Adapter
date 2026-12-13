package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import java.util.Objects;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.Tier;

public final class TranslatedPickaxeItem extends PickaxeItem {
    private final String itemPath;

    public TranslatedPickaxeItem(String itemPath, Tier tier, int attackDamage, float attackSpeed,
            Properties properties) {
        super(tier, properties.attributes(PickaxeItem.createAttributes(tier, attackDamage, attackSpeed)));
        this.itemPath = Objects.requireNonNull(itemPath, "itemPath");
    }




}
