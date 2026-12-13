package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import java.util.Objects;
import net.minecraft.world.item.ShovelItem;
import net.minecraft.world.item.Tier;

public final class TranslatedShovelItem extends ShovelItem {
    private final String itemPath;

    public TranslatedShovelItem(String itemPath, Tier tier, float attackDamage, float attackSpeed,
            Properties properties) {
        super(tier, properties.attributes(ShovelItem.createAttributes(tier, attackDamage, attackSpeed)));
        this.itemPath = Objects.requireNonNull(itemPath, "itemPath");
    }




}
