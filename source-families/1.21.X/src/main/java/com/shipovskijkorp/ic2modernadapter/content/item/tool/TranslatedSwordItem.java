package com.shipovskijkorp.ic2modernadapter.content.item.tool;

import java.util.Objects;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tier;

public final class TranslatedSwordItem extends SwordItem {
    private final String itemPath;

    public TranslatedSwordItem(String itemPath, Tier tier, int attackDamage, float attackSpeed,
            Properties properties) {
        super(tier, properties.attributes(SwordItem.createAttributes(tier, attackDamage, attackSpeed)));
        this.itemPath = Objects.requireNonNull(itemPath, "itemPath");
    }




}
