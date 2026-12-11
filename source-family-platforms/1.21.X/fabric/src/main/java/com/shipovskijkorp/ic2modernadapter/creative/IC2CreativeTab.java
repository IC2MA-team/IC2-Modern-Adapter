package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.OriginalCreativeTabLayout;
import com.shipovskijkorp.ic2modernadapter.worldgen.OreContent;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Fabric presentation of IC2's original creative tab. */
public final class IC2CreativeTab {
    private static boolean registered;

    public static synchronized void register() {
        if (registered) {
            return;
        }
        CreativeModeTab tab = FabricItemGroup.builder()
                .title(Component.translatable(OriginalCreativeTabLayout.TITLE_TRANSLATION_KEY))
                .icon(() -> IC2ContentRegistries.item(OriginalCreativeTabLayout.ICON_ITEM_PATH)
                        .get()
                        .getDefaultInstance())
                .displayItems((parameters, output) -> {
                    com.shipovskijkorp.ic2modernadapter.content.NativeContent.CREATIVE_ITEMS.forEach(entry -> acceptEntry(output, entry));
                    output.accept(IC2ContentRegistries.item("tritium_fuel_rod").get());
                    OreContent.creativeItems().forEach(output::accept);
                    for (var spec : com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec.values()) output.accept(IC2ContentRegistries.fluidBucket(spec.path()).get());
                    com.shipovskijkorp.ic2modernadapter.fluid.FluidCellCreativeItems.additionalStacks().forEach(output::accept);
                })
                .build();
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, id("ic2"), tab);
        registered = true;
    }

    private static void acceptEntry(CreativeModeTab.Output output, String entry) {
        output.accept(IC2Stacks.create(entry));
        ItemStack chargedOrFilled = createChargedOrFilledStack(entry);
        if (!chargedOrFilled.isEmpty()) {
            output.accept(chargedOrFilled);
        }
    }

    private static ItemStack createChargedOrFilledStack(String path) {
        EuStorageSpec storage = EuStorageSpec.fromBlockEntityPath(path);
        if (storage != null) {
            ItemStack filled = IC2Stacks.create(path);
            IC2Stacks.setBlockEntityEnergy(filled, storage.capacityEu());
            return filled;
        }
        if (path.equals("foam_sprayer") || path.equals("cf_pack")) {
            ItemStack filled = IC2Stacks.create(path);
            com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge.set(filled, com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge.capacity(filled));
            return filled;
        }
        if (path.equals("jetpack")) return com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.copyWithFuel(IC2Stacks.create(path), com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel.CAPACITY);
        EuElectricItemSpec electric = EuElectricItemSpec.fromItemPath(path);
        if (electric == null) return ItemStack.EMPTY;
        ItemStack charged = IC2Stacks.create(path);
        IC2Stacks.setEuStored(charged, electric.capacityEu());
        return charged;
    }

    private static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath("ic2ma", path);
    }

    private IC2CreativeTab() {
    }
}
