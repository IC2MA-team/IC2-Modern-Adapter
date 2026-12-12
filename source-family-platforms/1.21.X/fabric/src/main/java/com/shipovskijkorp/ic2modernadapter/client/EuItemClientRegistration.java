package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.energy.item.*;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
public final class EuItemClientRegistration {
    public static void register() {
        for (var kind : com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind.values()) {
            if (kind.directional()) ItemProperties.register(IC2ContentRegistries.item(kind.id).get(), ResourceLocation.fromNamespaceAndPath("ic2ma", "upgrade_direction"),
                    (stack, level, entity, seed) -> {
                        int dir = com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks.electricData(stack).getByte("dir");
                        return dir >= 1 && dir <= 6 ? dir / 8.0F : 0F;
                    });
        }
        net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry.ITEM.register((stack, index) -> index == 0 ? (0xFF000000 | net.minecraft.world.item.component.DyedItemColor.getOrDefault(stack, 0xFFFFFF)) : -1,
                IC2ContentRegistries.item("quantum_helmet").get(), IC2ContentRegistries.item("quantum_chestplate").get(), IC2ContentRegistries.item("quantum_leggings").get(), IC2ContentRegistries.item("quantum_boots").get());
        ItemProperties.register(IC2ContentRegistries.item("filled_fluid_cell").get(), ResourceLocation.fromNamespaceAndPath("ic2ma", "fluid"),
                (stack, level, entity, seed) -> com.shipovskijkorp.ic2modernadapter.fluid.FluidCellModelPredicate.value(stack));
        ItemProperties.register(IC2ContentRegistries.item("nano_saber").get(), ResourceLocation.fromNamespaceAndPath("ic2ma", "saber_active"), (stack, level, entity, seed) ->
                com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricMiningToolItem.active(stack) ? 1F : 0F);
        for (EuElectricItemSpec spec : EuElectricItemSpec.values()) {
            if (spec.isBattery()) ItemProperties.register(IC2ContentRegistries.item(spec.itemPath()).get(),
                    ResourceLocation.fromNamespaceAndPath("ic2ma", "charge_level"), (stack, level, entity, seed) ->
                            EuChargeMath.modelLevel(EuItemManager.stored(stack), EuItemManager.capacity(stack)) / 4.0F);
        }
    }
    private EuItemClientRegistration() {}
}
