package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import java.util.Objects;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.Tier;

public final class TranslatedAxeItem extends AxeItem {
    private final String itemPath;

    public TranslatedAxeItem(String itemPath, Tier tier, float attackDamage, float attackSpeed,
            Properties properties) {
        super(tier, properties.attributes(AxeItem.createAttributes(tier, attackDamage, attackSpeed)));
        this.itemPath = Objects.requireNonNull(itemPath, "itemPath");
    }




}
