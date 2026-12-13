package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;

public final class ReactorStacks {
    private static final String DAMAGE = "reactorDamage";
    public static String path(ItemStack stack) {
        if (stack.isEmpty()) return "";
        var id = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return id != null && id.getNamespace().equals("ic2ma") ? id.getPath() : "";
    }
    public static ReactorComponent spec(ItemStack stack) { return ReactorComponent.find(path(stack)); }
    public static int damage(ItemStack stack) {
        ReactorComponent spec = spec(stack);
        return spec == null ? 0 : Math.max(0, Math.min(spec.capacity(), IC2Stacks.electricData(stack).getInt(DAMAGE)));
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
        var tag = IC2Stacks.electricData(stack);
        if (damage > 0) tag.putInt(DAMAGE, damage); else tag.remove(DAMAGE);
        IC2Stacks.setElectricData(stack, tag);
    }
    public static boolean canRemain(ItemStack stack) {
        String id = path(stack);
        return spec(stack) != null || com.shipovskijkorp.ic2modernadapter.content.NativeContent.inGroup(id,
                com.shipovskijkorp.ic2modernadapter.content.NativeContent.Group.NUCLEAR_MATERIAL) || "tritium_fuel_rod".equals(id);
    }
    public static ReactorCycle.Cell cell(ItemStack stack) {
        return canRemain(stack) ? new ReactorCycle.Cell(path(stack), damage(stack), stack.getCount()) : null;
    }
    public static ItemStack apply(ItemStack before, ReactorCycle.Cell after) {
        if (after == null) return ItemStack.EMPTY;
        if (path(before).equals(after.path())) {
            if (spec(before) != null && damage(before) != after.damage()) setDamage(before, after.damage());
            return before;
        }
        if (com.shipovskijkorp.ic2modernadapter.content.NativeContent.get(after.path()) == null) return ItemStack.EMPTY;
        ItemStack result = IC2Stacks.create(after.path());
        result.setCount(after.count());
        setDamage(result, after.damage());
        return result;
    }
    public static boolean valid(ItemStack stack, boolean fluidMode) {
        ReactorComponent spec = spec(stack);
        return spec != null && (!fluidMode || spec.kind() != ReactorComponent.Kind.STORAGE || damage(stack) == 0);
    }
    private ReactorStacks() {}
}
