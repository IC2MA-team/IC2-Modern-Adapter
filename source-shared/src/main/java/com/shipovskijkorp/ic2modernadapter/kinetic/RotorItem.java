package com.shipovskijkorp.ic2modernadapter.kinetic;

import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;

public final class RotorItem extends LegacyTranslatedItem {
    public RotorItem(RotorSpec rotor,Properties properties) { super(rotor.id, properties.durability(rotor.durability)); }
}
