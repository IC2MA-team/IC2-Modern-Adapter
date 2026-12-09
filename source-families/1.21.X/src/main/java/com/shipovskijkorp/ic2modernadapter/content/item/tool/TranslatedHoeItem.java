package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import java.util.Objects;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Tier;

public final class TranslatedHoeItem extends HoeItem {
    private final String itemPath;

    public TranslatedHoeItem(String itemPath, Tier tier, int attackDamage, float attackSpeed,
            Properties properties) {
        super(tier, properties.attributes(HoeItem.createAttributes(tier, attackDamage, attackSpeed)));
        this.itemPath = Objects.requireNonNull(itemPath, "itemPath");
    }




}
