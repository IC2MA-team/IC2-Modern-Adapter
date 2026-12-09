package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.radiation.RadioactivitySpec;
import com.shipovskijkorp.ic2modernadapter.radiation.RadiationPlatform;
import java.util.Objects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** IC2 item that applies the original inventory radiation exposure while carried. */
public class RadioactiveItem extends LegacyTranslatedItem {
    private final String itemPath;

    public RadioactiveItem(String itemPath, Properties properties) {
        super(itemPath, properties);
        this.itemPath = Objects.requireNonNull(itemPath, "itemPath");
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        if (level.isClientSide() || !(entity instanceof LivingEntity living)) {
            return;
        }

        RadioactivitySpec exposure = RadioactivitySpec.forItemPath(com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack));
        if (exposure != null) {
            RadiationPlatform.applyTo(living, exposure.durationTicks(), exposure.amplifier());
        }
    }
}
