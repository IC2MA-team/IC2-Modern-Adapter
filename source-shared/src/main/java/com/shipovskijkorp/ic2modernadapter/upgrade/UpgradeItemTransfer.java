package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.platform.storage.ItemStorage;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;

/** Executes one sided item transfer with its own budget and explicit machine IO slots. */
final class UpgradeItemTransfer {
    private UpgradeItemTransfer() {}

    static void run(ItemStorage remote, Container inv, int[] inputs, int[] outputs,
                    IntUnaryOperator slotLimit, Predicate<ItemStack> filter, boolean pulling, int count) {
        ItemTransferBudget budget = new ItemTransferBudget(UpgradeKind.itemRate(count));
        if (pulling) {
            for (ItemStack resource:remote.resources()) {
                if (budget.exhausted()) break;
                if (resource.isEmpty() || !filter.test(resource)) continue;
                for (int slot:inputs) {
                    if (budget.exhausted()) break;
                    if (!inv.canPlaceItem(slot,resource)) continue;
                    ItemStack current=inv.getItem(slot);
                    if (!current.isEmpty()&&!ArmorVersionSupport.same(current,resource)) continue;
                    int request=budget.request(slotLimit.applyAsInt(slot),resource.getMaxStackSize(),current.getCount());
                    if (request<=0) continue;
                    ItemStack got=remote.extract(resource,request,false);
                    if (got.isEmpty()) continue;
                    if (current.isEmpty()) inv.setItem(slot,got); else current.grow(got.getCount());
                    budget.consume(got.getCount()); inv.setChanged();
                }
            }
        } else {
            for (int slot:outputs) {
                if (budget.exhausted()) break;
                ItemStack current=inv.getItem(slot);
                if (current.isEmpty()||!filter.test(current)) continue;
                int offered=budget.offer(current.getCount());
                ItemStack rest=remote.insert(current.copyWithCount(offered),false);
                int moved=budget.accepted(offered,rest.getCount());
                if (moved>0) {current.shrink(moved);budget.consume(moved);inv.setChanged();}
            }
        }
    }
}
