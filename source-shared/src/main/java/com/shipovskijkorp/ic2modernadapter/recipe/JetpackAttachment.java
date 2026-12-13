package com.shipovskijkorp.ic2modernadapter.recipe;

import com.shipovskijkorp.ic2modernadapter.energy.item.AttachedJetpackEnergy;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import java.util.function.IntFunction;
import net.minecraft.world.item.ItemStack;

/** Dynamic three-component craft. The actual armor stack, never a fixed recipe output, is copied. */
public final class JetpackAttachment {
    private JetpackAttachment() {}

    public static boolean canAttach(ItemStack stack) {
        if (!AttachedJetpackEnergy.isChest(stack) || AttachedJetpackEnergy.attached(stack)) return false;
        return switch (IC2Stacks.path(stack)) {
            case "jetpack", "jetpack_electric", "quantum_chestplate" -> false;
            default -> true;
        };
    }

    public static boolean matches(int size, IntFunction<ItemStack> slots) {
        return inputs(size, slots) != null;
    }

    private static Inputs inputs(int size, IntFunction<ItemStack> slots) {
        ItemStack jetpack = ItemStack.EMPTY, armor = ItemStack.EMPTY;
        boolean plate = false;
        for (int i = 0; i < size; i++) {
            ItemStack stack = slots.apply(i);
            if (stack.isEmpty()) continue;
            switch (IC2Stacks.path(stack)) {
                case "jetpack_electric" -> {
                    if (!jetpack.isEmpty()) return null;
                    jetpack = stack;
                }
                case "jetpack_attachment_plate" -> {
                    if (plate) return null;
                    plate = true;
                }
                default -> {
                    if (!armor.isEmpty() || !canAttach(stack)) return null;
                    armor = stack;
                }
            }
        }
        return jetpack.isEmpty() || armor.isEmpty() || !plate ? null : new Inputs(jetpack, armor);
    }

    public static ItemStack assemble(int size, IntFunction<ItemStack> slots) {
        Inputs inputs = inputs(size, slots);
        if (inputs == null) return ItemStack.EMPTY;
        ItemStack result = inputs.armor().copyWithCount(1);
        AttachedJetpackEnergy.attach(result);
        EuItemManager.charge(result, EuItemManager.stored(inputs.jetpack()), Integer.MAX_VALUE, true, false);
        return result;
    }

    private record Inputs(ItemStack jetpack, ItemStack armor) {}
}
