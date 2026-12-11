package com.shipovskijkorp.ic2modernadapter.machine;

import com.shipovskijkorp.ic2modernadapter.fluid.Ic2FluidSpec;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackFuel;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData;
import com.shipovskijkorp.ic2modernadapter.fluid.FluidCellHandlerLogic;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import com.shipovskijkorp.ic2modernadapter.content.item.FoamCharge;
import com.shipovskijkorp.ic2modernadapter.content.item.FoamSprayerItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Loader-neutral fluid-container rules used by the Fluid/Solid Canning Machine. */
public final class CannerFluidContainers {
    public static final int CELL_AMOUNT_MB = 1000;

    public record DrainResult(Ic2FluidKind fluid, int amountMb, ItemStack emptyContainer) {}
    public record FillResult(Ic2FluidKind fluid, int amountMb, ItemStack filledContainer) {}

    public static DrainResult drain(ItemStack stack) { return drain(stack, Integer.MAX_VALUE); }

    public static DrainResult drain(ItemStack stack, int maxAmount) {
        if (stack == null || stack.isEmpty()) {
            return null;
        }
        if (JetpackFuel.isPack(stack)) {
            int stored = JetpackFuel.stored(stack);
            int drained = Math.min(stored, Math.max(0, maxAmount));
            return drained == 0 ? null : new DrainResult(Ic2FluidKind.BIOGAS, drained, JetpackFuel.copyWithFuel(stack, stored - drained));
        }
        if (FoamCharge.isTank(stack)) {
            int stored = FoamCharge.get(stack);
            int amount = Math.min(stored, Math.max(0, maxAmount));
            if (amount <= 0) return null;
            ItemStack empty = stack.copy();
            empty.setCount(1);
            FoamCharge.set(empty, stored - amount);
            return new DrainResult(Ic2FluidKind.CONSTRUCTION_FOAM, amount, empty);
        }
        String id = itemId(stack);
        for (Ic2FluidSpec spec : Ic2FluidSpec.values()) {
            if (id.equals("ic2ma:" + spec.bucketPath())) {
                return new DrainResult(Ic2FluidKind.byKey(spec.path()), CELL_AMOUNT_MB, item("minecraft:bucket"));
            }
        }
        return switch (id) {
            case "minecraft:water_bucket" -> new DrainResult(Ic2FluidKind.WATER, CELL_AMOUNT_MB, item("minecraft:bucket"));
            case "minecraft:lava_bucket" -> new DrainResult(Ic2FluidKind.LAVA, CELL_AMOUNT_MB, item("minecraft:bucket"));
            case "minecraft:milk_bucket" -> new DrainResult(Ic2FluidKind.MILK, CELL_AMOUNT_MB, item("minecraft:bucket"));
            // The original single-item cell family predates the newer *_fluid_cell IDs.
            case "ic2ma:water_cell" -> new DrainResult(Ic2FluidKind.WATER, CELL_AMOUNT_MB, item("ic2ma:empty_cell"));
            case "ic2ma:lava_cell" -> new DrainResult(Ic2FluidKind.LAVA, CELL_AMOUNT_MB, item("ic2ma:empty_cell"));
            default -> drainFluidCell(stack);
        };
    }

    private static DrainResult drainFluidCell(ItemStack stack) {
        var contents = FluidCellData.read(stack);
        Ic2FluidKind fluid = kindOf(contents.fluid());
        if (contents.isEmpty() || fluid.isEmpty() || !contents.fluidData().isEmpty()) return null;
        return new DrainResult(fluid, contents.amountMillibuckets(),
                FluidCellData.withContents(stack, Fluids.EMPTY, 0));
    }

    public static FillResult fill(ItemStack stack, Ic2FluidKind fluid, int availableMb) {
        if (stack == null || stack.isEmpty() || fluid == null || fluid.isEmpty() || availableMb <= 0) {
            return null;
        }
        if (JetpackFuel.isPack(stack)) {
            if (fluid != Ic2FluidKind.BIOGAS) return null;
            int stored = JetpackFuel.stored(stack), accepted = Math.min(availableMb, JetpackFuel.CAPACITY - stored);
            return accepted <= 0 ? null : new FillResult(fluid, accepted, JetpackFuel.copyWithFuel(stack, stored + accepted));
        }
        if (FoamCharge.isTank(stack)) {
            if (fluid != Ic2FluidKind.CONSTRUCTION_FOAM) return null;
            int stored = FoamCharge.get(stack);
            int amount = Math.min(availableMb, FoamCharge.capacity(stack) - stored);
            if (amount <= 0) return null;
            ItemStack filled = stack.copy();
            filled.setCount(1);
            FoamCharge.set(filled, stored + amount);
            return new FillResult(fluid, amount, filled);
        }
        if (FluidCellData.isFluidCell(stack)) {
            Fluid nativeFluid = nativeFluid(fluid);
            var result = FluidCellHandlerLogic.fill(stack, nativeFluid, availableMb, new net.minecraft.nbt.CompoundTag());
            return result.amountMillibuckets() <= 0 ? null : new FillResult(fluid, result.amountMillibuckets(), result.container());
        }
        if (availableMb < CELL_AMOUNT_MB) return null;
        String id = itemId(stack);
        if ("minecraft:bucket".equals(id)) {
            if (fluid == Ic2FluidKind.WATER) {
                return new FillResult(fluid, CELL_AMOUNT_MB, item("minecraft:water_bucket"));
            }
            if (fluid == Ic2FluidKind.LAVA) {
                return new FillResult(fluid, CELL_AMOUNT_MB, item("minecraft:lava_bucket"));
            }
            Ic2FluidSpec spec = Ic2FluidSpec.find(fluid.key());
            if (spec == null) return null;
            ItemStack bucket = item("ic2ma:" + spec.bucketPath());
            return bucket.isEmpty() ? null : new FillResult(fluid, CELL_AMOUNT_MB, bucket);
        }
        String variant = com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack);
        if ("empty_cell".equals(variant)) {
            String filledPath = fluid == Ic2FluidKind.WATER ? "water_cell"
                    : fluid == Ic2FluidKind.LAVA ? "lava_cell" : null;
            ItemStack filled = filledPath == null ? ItemStack.EMPTY : item("ic2ma:" + filledPath);
            return filled.isEmpty() ? null : new FillResult(fluid, CELL_AMOUNT_MB, filled);
        }
        return null;
    }

    public static boolean isEmptyContainer(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (JetpackFuel.isPack(stack)) return JetpackFuel.stored(stack) < JetpackFuel.CAPACITY;
        if (FoamCharge.isTank(stack)) return FoamCharge.get(stack) < FoamCharge.capacity(stack);
        return "minecraft:bucket".equals(itemId(stack))
                || "empty_cell".equals(com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack))
                || (FluidCellData.isFluidCell(stack) && FluidCellData.read(stack).isEmpty());
    }

    public static Ic2FluidKind fluidOfCell(ItemStack stack) {
        return kindOf(FluidCellData.read(stack).fluid());
    }

    public static Ic2FluidKind fluidForPath(String path) {
        if (!com.shipovskijkorp.ic2modernadapter.content.NativeContent.inGroup(path,
                com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.FLUID_CELL)) return Ic2FluidKind.EMPTY;
        return Ic2FluidKind.byKey(path.substring(0, path.length() - "_fluid_cell".length()));
    }

    private static Ic2FluidKind kindOf(Fluid fluid) {
        var id = FluidCellData.fluidId(fluid);
        if (id == null) return Ic2FluidKind.EMPTY;
        if (fluid == Fluids.WATER) return Ic2FluidKind.WATER;
        if (fluid == Fluids.LAVA) return Ic2FluidKind.LAVA;
        return "ic2ma".equals(id.getNamespace()) ? Ic2FluidKind.byKey(id.getPath()) : Ic2FluidKind.EMPTY;
    }

    private static Fluid nativeFluid(Ic2FluidKind kind) {
        if (kind == Ic2FluidKind.WATER) return Fluids.WATER;
        if (kind == Ic2FluidKind.LAVA) return Fluids.LAVA;
        return BuiltInRegistries.FLUID.getOptional(ResourceLocation.tryParse("ic2ma:" + kind.key())).orElse(Fluids.EMPTY);
    }

    public static ItemStack fluidCell(Ic2FluidKind fluid) {
        if (fluid == null || fluid.isEmpty()) {
            return item("ic2ma:empty_fluid_cell");
        }
        return item("ic2ma:" + fluid.key() + "_fluid_cell");
    }

    public static ItemStack representativeFluidStack(Ic2FluidKind fluid) {
        if (fluid == Ic2FluidKind.WATER) {
            ItemStack bucket = item("minecraft:water_bucket");
            if (!bucket.isEmpty()) {
                return bucket;
            }
        }
        if (fluid == Ic2FluidKind.LAVA) {
            ItemStack bucket = item("minecraft:lava_bucket");
            if (!bucket.isEmpty()) {
                return bucket;
            }
        }
        if (fluid == Ic2FluidKind.MILK) {
            ItemStack bucket = item("minecraft:milk_bucket");
            if (!bucket.isEmpty()) {
                return bucket;
            }
        }
        return fluidCell(fluid);
    }

    public static ItemStack item(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            return ItemStack.EMPTY;
        }
        return BuiltInRegistries.ITEM.getOptional(location)
                .map(ItemStack::new)
                .orElse(ItemStack.EMPTY);
    }

    public static String itemId(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return "";
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id == null ? "" : id.toString();
    }

    private CannerFluidContainers() {
    }
}
