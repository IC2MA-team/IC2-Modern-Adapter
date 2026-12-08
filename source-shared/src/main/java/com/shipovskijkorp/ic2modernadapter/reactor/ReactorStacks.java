package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class ReactorStacks {
    private static final String DAMAGE = "reactorDamage";
    public static String path(ItemStack stack) {
        if (stack.isEmpty()) return "";
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && id.getNamespace().equals("ic2") ? id.getPath() : "";
    }
    public static ReactorComponent spec(ItemStack stack) { return ReactorComponent.find(path(stack)); }
    public static int damage(ItemStack stack) {
        ReactorComponent spec = spec(stack);
        return spec == null ? 0 : Math.max(0, Math.min(spec.capacity(), IC2VariantStacks.electricData(stack).getInt(DAMAGE)));
    }
    public static int recipeDamage(ItemStack stack) {
        ReactorComponent spec = spec(stack);
        return spec == null ? stack.getDamageValue() : spec.recipeMetadata(damage(stack));
    }
    public static void setRecipeDamage(ItemStack stack, int damage) {
        if (spec(stack) != null) setDamage(stack, damage); else stack.setDamageValue(damage);
    }
    public static void setDamage(ItemStack stack, int damage) {
        ReactorComponent spec = spec(stack);
        if (spec == null || spec.capacity() <= 0) return;
        damage = Math.max(0, Math.min(spec.capacity(), damage));
        var tag = IC2VariantStacks.electricData(stack);
        if (damage > 0) tag.putInt(DAMAGE, damage); else tag.remove(DAMAGE);
        IC2VariantStacks.setElectricData(stack, tag);
    }
    private static String cellPath(ItemStack stack) {
        String id = path(stack);
        if ("nuclear".equals(id)) {
            String key = IC2VariantStacks.variantKey(stack);
            if (key != null && key.startsWith("nuclear/")) return key;
        }
        return id;
    }
    public static boolean canRemain(ItemStack stack) {
        // IC2 nuclear resources implement IBaseReactorComponent (but cannot be inserted).
        String id = path(stack);
        return spec(stack) != null || "nuclear".equals(id) || "tritium_fuel_rod".equals(id);
    }
    public static ReactorCycle.Cell cell(ItemStack stack) {
        return canRemain(stack) ? new ReactorCycle.Cell(cellPath(stack), damage(stack), stack.getCount()) : null;
    }
    public static ItemStack apply(ItemStack before, ReactorCycle.Cell after) {
        if (after == null) return ItemStack.EMPTY;
        if (cellPath(before).equals(after.path())) {
            if (spec(before) != null && damage(before) != after.damage()) setDamage(before, after.damage());
            return before;
        }
        if (after.path().contains("/")) return IC2VariantStacks.create(after.path());
        // This adapter registers the originally missing tritium output, outside the reference manifest.
        if ("tritium_fuel_rod".equals(after.path())) {
            return com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers.item("ic2:tritium_fuel_rod");
        }
        return ItemStack.EMPTY;
    }
    public static boolean valid(ItemStack stack, boolean fluidMode) {
        ReactorComponent spec = spec(stack);
        return spec != null && (!fluidMode || spec.kind() != ReactorComponent.Kind.STORAGE || damage(stack) == 0);
    }
    private ReactorStacks() {}
}
