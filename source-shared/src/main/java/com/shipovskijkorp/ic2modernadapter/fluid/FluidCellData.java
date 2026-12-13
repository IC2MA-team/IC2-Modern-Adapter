package com.shipovskijkorp.ic2modernadapter.fluid;

import com.shipovskijkorp.ic2modernadapter.content.NativeContent;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.FlowingFluid;

/**
 * Canonical, loader-neutral contents for the universal IC2 fluid cell.
 *
 * <p>The nested {@code Fluid} compound deliberately follows the original 1.12.2 format
 * ({@code FluidName} + {@code Amount}). The temporary ic2ma-prefixed fields written by the
 * first modern implementation are still accepted and migrated on the next change.</p>
 */
public final class FluidCellData {
    public static final int CAPACITY_MILLIBUCKETS = 1_000;
    public static final long CAPACITY_DROPLETS = FluidCellMath.CAPACITY_DROPLETS;

    private static final String FLUID_TAG = "Fluid";
    private static final String FLUID_NAME_TAG = "FluidName";
    private static final String FLUID_AMOUNT_TAG = "Amount";
    private static final String LEGACY_FLUID_KEY = "ic2maFluidCellFluid";
    private static final String LEGACY_AMOUNT_KEY = "ic2maFluidCellAmount";

    private FluidCellData() {}

    public record Contents(Fluid fluid, long amountDroplets, CompoundTag fluidData) {
        public Contents {
            amountDroplets = fluid == null || fluid == Fluids.EMPTY
                    ? 0L : FluidCellMath.quantizeDroplets(amountDroplets);
            fluidData = fluidData == null ? new CompoundTag() : fluidData.copy();
        }

        public CompoundTag fluidData() {
            return fluidData.copy();
        }

        public boolean isEmpty() {
            return fluid == null || fluid == Fluids.EMPTY || amountDroplets <= 0L;
        }

        public int amountMillibuckets() {
            return FluidCellMath.toMillibuckets(amountDroplets);
        }
    }

    public static Contents empty() {
        return new Contents(Fluids.EMPTY, 0L, new CompoundTag());
    }

    public static boolean isFluidCell(ItemStack stack) {
        return stack != null && !stack.isEmpty() && NativeContent.inGroup(
                com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack),
                NativeContent.Group.FLUID_CELL);
    }

    public static Contents read(ItemStack stack) {
        if (!isFluidCell(stack)) return empty();

        CompoundTag data = IC2Stacks.electricData(stack);
        if (data.contains(LEGACY_FLUID_KEY) || data.contains(LEGACY_AMOUNT_KEY)) {
            if (!data.contains(LEGACY_FLUID_KEY) || !data.contains(LEGACY_AMOUNT_KEY)) return empty();
            Fluid legacyFluid = resolveFluidName(data.getString(LEGACY_FLUID_KEY));
            long amount = FluidCellMath.quantizeDroplets(data.getLong(LEGACY_AMOUNT_KEY));
            if (legacyFluid == Fluids.EMPTY || amount <= 0L) return empty();
            CompoundTag serialized = data.getCompound(FLUID_TAG);
            return new Contents(legacyFluid, amount, serialized.getCompound("Tag"));
        }

        if (data.contains(FLUID_TAG)) {
            if (!data.contains(FLUID_TAG, CompoundTag.TAG_COMPOUND)) return empty();
            CompoundTag serialized = data.getCompound(FLUID_TAG);
            Fluid fluid = resolveFluidName(serialized.getString(FLUID_NAME_TAG));
            int amount = serialized.getInt(FLUID_AMOUNT_TAG);
            long droplets = FluidCellMath.toDroplets(Math.max(0, Math.min(CAPACITY_MILLIBUCKETS, amount)));
            if (fluid == Fluids.EMPTY || droplets <= 0L) return empty();
            return new Contents(fluid, droplets, serialized.getCompound("Tag"));
        }

        String path = com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.itemPath(stack);
        ResourceLocation staticFluidId = staticFluidId(path);
        if (staticFluidId == null) return empty();
        Fluid fluid = BuiltInRegistries.FLUID.getOptional(staticFluidId).orElse(Fluids.EMPTY);
        return fluid == Fluids.EMPTY ? empty() : new Contents(fluid, CAPACITY_DROPLETS, new CompoundTag());
    }

    public static ItemStack withContents(ItemStack source, Fluid fluid, long amountDroplets) {
        return withContents(source, fluid, amountDroplets, new CompoundTag());
    }

    public static ItemStack withContents(ItemStack source, Fluid fluid, long amountDroplets, CompoundTag fluidData) {
        long amount = FluidCellMath.quantizeDroplets(amountDroplets);
        if (fluid == null || fluid == Fluids.EMPTY || amount <= 0L) {
            return copyExtraData(source, IC2Stacks.create("empty_fluid_cell"), false, null, 0L, new CompoundTag());
        }

        Fluid normalized = normalizeFluid(fluid);
        long normalizedAmount = Math.min(CAPACITY_DROPLETS, amount);
        String path = staticCellPath(normalized, normalizedAmount);
        ItemStack result = IC2Stacks.create(path == null ? "filled_fluid_cell" : path);
        return copyExtraData(source, result, true, normalized, normalizedAmount, fluidData);
    }

    private static ItemStack copyExtraData(ItemStack source, ItemStack result, boolean filled,
            Fluid fluid, long amountDroplets, CompoundTag fluidData) {
        IC2Stacks.copyItemState(source, result);
        CompoundTag data = IC2Stacks.electricData(source);
        data.remove(LEGACY_FLUID_KEY);
        data.remove(LEGACY_AMOUNT_KEY);
        data.remove("ic2maFluidCellData");
        data.remove(FLUID_TAG);

        boolean needsSerializedFluid = filled
                && (staticCellPath(fluid, amountDroplets) == null || amountDroplets < CAPACITY_DROPLETS
                || (fluidData != null && !fluidData.isEmpty()));
        if (needsSerializedFluid) {
            CompoundTag serialized = new CompoundTag();
            serialized.putString(FLUID_NAME_TAG, serializedFluidName(fluid));
            serialized.putInt(FLUID_AMOUNT_TAG, FluidCellMath.toMillibuckets(amountDroplets));
            if (fluidData != null && !fluidData.isEmpty()) serialized.put("Tag", fluidData.copy());
            data.put(FLUID_TAG, serialized);
        }

        IC2Stacks.setElectricData(result, data);
        return result;
    }

    public static Fluid normalizeFluid(Fluid fluid) {
        if (fluid instanceof FlowingFluid flowing) return flowing.getSource();
        return fluid;
    }

    public static ResourceLocation fluidId(Fluid fluid) {
        return fluid == null || fluid == Fluids.EMPTY ? null : BuiltInRegistries.FLUID.getKey(normalizeFluid(fluid));
    }

    private static String serializedFluidName(Fluid fluid) {
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        if (id == null) return "";
        return id.toString();
    }

    private static Fluid resolveFluidName(String name) {
        if (name == null || name.isBlank()) return Fluids.EMPTY;

        ResourceLocation id = legacyFluidId(name);
        if (id == null) return Fluids.EMPTY;
        return normalizeFluid(BuiltInRegistries.FLUID.getOptional(id).orElse(Fluids.EMPTY));
    }

    static ResourceLocation legacyFluidId(String name) {
        if (name == null || name.isBlank()) return null;
        ResourceLocation parsed = ResourceLocation.tryParse(name);
        if (parsed != null && name.indexOf(':') >= 0) {
            if ("ic2".equals(parsed.getNamespace())) {
                return ResourceLocation.tryParse("ic2ma:" + parsed.getPath());
            }
            return parsed;
        }

        if (name.startsWith("ic2")) {
            String path = name.substring(3);
            if (Ic2FluidSpec.find(path) != null) {
                return ResourceLocation.tryParse("ic2ma:" + path);
            }
        }

        if ("water".equals(name) || "lava".equals(name)) {
            return ResourceLocation.tryParse("minecraft:" + name);
        }

        ResourceLocation uniqueMatch = null;
        for (Fluid candidate : BuiltInRegistries.FLUID) {
            ResourceLocation candidateId = BuiltInRegistries.FLUID.getKey(candidate);
            if (candidateId != null && candidateId.getPath().equals(name)) {
                if (uniqueMatch != null) return null;
                uniqueMatch = candidateId;
            }
        }
        return uniqueMatch;
    }

    private static ResourceLocation staticFluidId(String itemPath) {
        if (itemPath == null || !itemPath.endsWith("_fluid_cell")) return null;
        String fluidPath = itemPath.substring(0, itemPath.length() - "_fluid_cell".length());
        if ("water".equals(fluidPath) || "lava".equals(fluidPath)) {
            return ResourceLocation.tryParse("minecraft:" + fluidPath);
        }
        if (Ic2FluidSpec.find(fluidPath) != null) {
            return ResourceLocation.tryParse("ic2ma:" + fluidPath);
        }
        return null;
    }

    private static String staticCellPath(Fluid fluid, long amountDroplets) {
        if (amountDroplets < CAPACITY_DROPLETS) return null;
        ResourceLocation fluidId = BuiltInRegistries.FLUID.getKey(fluid);
        if (fluidId == null) return null;
        String fluidPath = fluidId.getPath();
        String path;
        if ("minecraft".equals(fluidId.getNamespace())) {
            if (!"water".equals(fluidPath) && !"lava".equals(fluidPath)) return null;
            path = fluidPath + "_fluid_cell";
        } else if ("ic2ma".equals(fluidId.getNamespace()) && Ic2FluidSpec.find(fluidPath) != null) {
            path = fluidPath + "_fluid_cell";
        } else {
            return null;
        }
        return NativeContent.inGroup(path, NativeContent.Group.FLUID_CELL) ? path : null;
    }

    public static net.minecraft.network.chat.Component displayNameComponent(Fluid fluid) {
        if (fluid == null || fluid == Fluids.EMPTY) return net.minecraft.network.chat.Component.empty();
        ResourceLocation id = BuiltInRegistries.FLUID.getKey(fluid);
        if (id != null && "ic2ma".equals(id.getNamespace())) {
            Ic2FluidSpec spec = Ic2FluidSpec.find(id.getPath());
            if (spec != null) return net.minecraft.network.chat.Component.translatable(spec.translationKey());
        }
        if (fluid == Fluids.WATER) return net.minecraft.network.chat.Component.translatable("block.minecraft.water");
        if (fluid == Fluids.LAVA) return net.minecraft.network.chat.Component.translatable("block.minecraft.lava");
        net.minecraft.world.level.block.state.BlockState blockState = fluid.defaultFluidState().createLegacyBlock();
        if (!blockState.isAir()) return net.minecraft.network.chat.Component.translatable(blockState.getBlock().getDescriptionId());
        return net.minecraft.network.chat.Component.literal(id == null ? "unknown" : id.toString());
    }
}
