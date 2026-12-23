package com.shipovskijkorp.ic2modernadapter.creative;

import com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellCreativeItems;
import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.worldgen.OreContent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

/** Shared stack construction and filtering for all four loader targets. */
public final class IC2CreativeItems {
    /** Use the real charge and let Minecraft draw the ordinary item bar. */
    public static ItemStack icon(boolean development) {
        ItemStack laser = IC2Stacks.create(CreativeTabContent.ICON_ITEM_PATH);
        IC2Stacks.setEuStored(laser, development ? 0L : EuElectricItemSpec.MINING_LASER.capacityEu());
        return laser;
    }

    public static void displayItems(CreativeModeTab.Output output, boolean development) {
        for (String path : CreativeTabContent.paths(development)) {
            output.accept(IC2Stacks.create(path));
            ItemStack chargedOrFilled = createChargedOrFilledStack(path);
            if (!chargedOrFilled.isEmpty()) output.accept(chargedOrFilled);
        }
        if (!development) for (var crop : com.shipovskijkorp.ic2modernadapter.crop.CropKind.cultivars())
            output.accept(com.shipovskijkorp.ic2modernadapter.crop.CropSeeds.create(crop, com.shipovskijkorp.ic2modernadapter.crop.CropGenome.BASE, 4));
        for (ItemStack stack : OreContent.creativeItems()) acceptAdditional(output, stack, development);
        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
            acceptAdditional(output, new ItemStack(IC2ContentRegistries.fluidBucket(spec.path()).get()), development);
        }
        for (ItemStack stack : FluidCellCreativeItems.additionalStacks()) acceptAdditional(output, stack, development);
    }

    private static void acceptAdditional(CreativeModeTab.Output output, ItemStack stack, boolean development) {
        if (stack.isEmpty()) return;
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        if (id != null && CreativeTabContent.belongsToTab(id.getNamespace(), id.getPath(), development)) {
            output.accept(stack);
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
            FoamCharge.set(filled, FoamCharge.capacity(filled));
            return filled;
        }
        if (path.equals("jetpack")) return JetpackFuel.copyWithFuel(IC2Stacks.create(path), JetpackFuel.CAPACITY);
        EuElectricItemSpec electric = EuElectricItemSpec.fromItemPath(path);
        if (electric == null) return ItemStack.EMPTY;
        ItemStack charged = IC2Stacks.create(path);
        IC2Stacks.setEuStored(charged, electric.capacityEu());
        return charged;
    }

    private IC2CreativeItems() {}
}
