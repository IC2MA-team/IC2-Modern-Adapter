package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.machine.CannerFluidContainers;
import com.shipovskijkorp.ic2modernadapter.machine.Ic2FluidKind;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Consume sealed cans/cells only when their empty containers can be returned. */
public final class ArmorConsumables {
    private ArmorConsumables() {}

    public static boolean eatCans(Player player, int slot) {
        ItemStack food = player.getInventory().getItem(slot);
        if (!"ic2:filled_tin_can".equals(CannerFluidContainers.itemId(food))) return false;
        int count = Math.min(food.getCount(), 20 - player.getFoodData().getFoodLevel());
        if (count <= 0) return false;
        ItemStack empty = IC2VariantStacks.create("crafting/tin_can");
        if (empty.isEmpty()) return false;
        empty.setCount(count);
        if (!exchange(player, slot, count, empty)) return false;
        player.getFoodData().eat(count, (float) count);
        player.playSound(net.minecraft.sounds.SoundEvents.GENERIC_EAT, 1, 1);
        return true;
    }

    public static boolean autoFeed(Player player) {
        for (int i = 0; i < player.getInventory().items.size(); i++) {
            if ("ic2:filled_tin_can".equals(CannerFluidContainers.itemId(player.getInventory().getItem(i))))
                return eatCans(player, i);
        }
        return false;
    }

    public static int supplyAir(Player player, int neededMb) {
        int supplied = 0;
        for (int i = 0; i < player.getInventory().items.size() && neededMb - supplied >= 7; i++) {
            ItemStack stack = player.getInventory().getItem(i);
            var drain = CannerFluidContainers.drain(stack);
            if (drain == null || drain.fluid() != Ic2FluidKind.AIR || drain.amountMb() < 7
                    || drain.amountMb() > neededMb - supplied || drain.emptyContainer().isEmpty()) continue;
            if (exchange(player, i, 1, drain.emptyContainer())) supplied += drain.amountMb();
        }
        return supplied;
    }

    /** Preflight the output before modifying the source. Inventory operations are on the server thread. */
    private static boolean exchange(Player player, int slot, int consume, ItemStack output) {
        var inventory = player.getInventory();
        ItemStack input = inventory.getItem(slot);
        if (output.isEmpty() || consume <= 0 || consume > input.getCount()) return false;
        if (input.getCount() == consume && output.getCount() <= output.getMaxStackSize()) {
            inventory.setItem(slot, output.copy());
            inventory.setChanged();
            return true;
        }
        int room = 0;
        for (int i = 0; i < inventory.items.size(); i++) {
            if (i == slot) continue;
            ItemStack existing = inventory.getItem(i);
            if (existing.isEmpty()) room += output.getMaxStackSize();
            else if (ArmorVersionSupport.same(existing, output)) room += Math.max(0, existing.getMaxStackSize() - existing.getCount());
            if (room >= output.getCount()) break;
        }
        if (room < output.getCount()) return false;
        // Insert explicitly in the simulated main-inventory slots, avoiding offhand/creative insertion differences.
        ItemStack result = output.copy();
        for (int pass = 0; pass < 2 && !result.isEmpty(); pass++) {
            for (int i = 0; i < inventory.items.size() && !result.isEmpty(); i++) {
                if (i == slot) continue;
                ItemStack existing = inventory.getItem(i);
                if (pass == 0 && !existing.isEmpty() && ArmorVersionSupport.same(existing, result)) {
                    int n = Math.min(result.getCount(), Math.max(0, existing.getMaxStackSize() - existing.getCount()));
                    existing.grow(n); result.shrink(n);
                } else if (pass == 1 && existing.isEmpty()) {
                    int n = Math.min(result.getCount(), result.getMaxStackSize());
                    ItemStack inserted = result.copy(); inserted.setCount(n);
                    inventory.setItem(i, inserted); result.shrink(n);
                }
            }
        }
        input.shrink(consume);
        inventory.setChanged();
        return true;
    }
}
