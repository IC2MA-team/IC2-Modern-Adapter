package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.machine.ProcessingUpgradeRates;
import com.shipovskijkorp.ic2modernadapter.platform.PlatformServices;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.Direction;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import java.util.function.IntUnaryOperator;
import java.util.function.Predicate;
import net.minecraft.world.level.material.Fluid;

/** Shared, server-only processing and transfer implementation. Explicit IO slots keep batteries
 * and upgrade modules out of item transfer, regardless of the adjacent face. */
public final class MachineUpgrades {
    private MachineUpgrades() {}
    public static boolean accepts(String machine, ItemStack stack) {
        return UpgradeProfiles.accepts(machine, ContentIdentity.itemPath(stack));
    }
    public static ProcessingUpgradeRates rates(Container inv, String machine, int first, int size,
                                                int ticks, long demand, long capacity, int tier) {
        int speed=0, transformer=0, storage=0;
        for (int i=first;i<first+size;i++) {
            ItemStack stack=inv.getItem(i);
            UpgradeKind kind=UpgradeKind.of(ContentIdentity.itemPath(stack));
            if (!UpgradeProfiles.accepts(machine,kind)) continue;
            switch (kind) {
                case OVERCLOCKER -> speed+=stack.getCount();
                case TRANSFORMER -> transformer+=stack.getCount();
                case ENERGY_STORAGE -> storage+=stack.getCount();
                default -> { }
            }
        }
        return ProcessingUpgradeRates.calculate(ticks,(int)demand,(int)capacity,tier,speed,transformer,storage);
    }
    public static int redstone(Container inv, int first, int size, int signal) {
        for (int i=first;i<first+size;i++) {
            // One inversion per occupied slot, not per item in the stack.
            if ("redstone_inverter_upgrade".equals(ContentIdentity.itemPath(inv.getItem(i)))) signal=15-signal;
        }
        return signal;
    }
    public static void tick(BlockEntity be, Container inv, String machine, int first, int size, int[] inputs, int[] outputs) {
        tick(be,inv,machine,first,size,inputs,outputs,slot->inv.getMaxStackSize(), f->true,f->true);
    }
    public static void tick(BlockEntity be, Container inv, String machine, int first, int size, int[] inputs, int[] outputs,
                            IntUnaryOperator slotLimit, Predicate<Fluid> fluidIn, Predicate<Fluid> fluidOut) {
        var level=be.getLevel(); var pos=be.getBlockPos();
        if (level==null || level.isClientSide() || be.isRemoved()) return;
        for (int i=first;i<first+size;i++) {
            ItemStack module=inv.getItem(i);
            UpgradeKind kind=UpgradeKind.of(ContentIdentity.itemPath(module));
            if (!UpgradeProfiles.accepts(machine,kind) || !kind.directional()) continue;
            int dir=IC2Stacks.electricData(module).getByte("dir");
            Predicate<ItemStack> filter=kind.advanced()?UpgradeFilter.predicate(module, level.registryAccess()):s->true;
            for (Direction side:Direction.values()) {
                var target=pos.relative(side);
                if (!UpgradeKind.allowsSide(dir,side.get3DDataValue()) || !level.hasChunkAt(target)) continue;
                if (kind.fluid()) {
                    var remote=PlatformServices.fluids(level,target,side.getOpposite());
                    var local=PlatformServices.fluids(level,pos,side);
                    if (remote==null||local==null) continue;
                    if (kind.pulling()) remote.moveTo(local,fluidIn,UpgradeKind.fluidRate(module.getCount()),false);
                    else local.moveTo(remote,fluidOut,UpgradeKind.fluidRate(module.getCount()),false,
                            be instanceof MachineFluidPorts ports ? ports::recoverOutput : null);
                } else {
                    var remote=PlatformServices.items(level,target,side.getOpposite());
                    if (remote==null) continue;
                    int remaining=UpgradeKind.itemRate(module.getCount());
                    if (kind.pulling()) {
                        for (ItemStack resource:remote.resources()) {
                            if (remaining<=0) break;
                            if (resource.isEmpty() || !filter.test(resource)) continue;
                            for (int slot:inputs) {
                                if (remaining<=0) break;
                                if (!inv.canPlaceItem(slot,resource)) continue;
                                ItemStack current=inv.getItem(slot);
                                if (!current.isEmpty()&&!ArmorVersionSupport.same(current,resource)) continue;
                                int room=Math.min(slotLimit.applyAsInt(slot),resource.getMaxStackSize())-current.getCount();
                                int request=Math.min(room,remaining);
                                if (request<=0) continue;
                                ItemStack got=remote.extract(resource,request,false);
                                if (got.isEmpty()) continue;
                                if (current.isEmpty()) inv.setItem(slot,got); else current.grow(got.getCount());
                                remaining-=got.getCount(); inv.setChanged();
                            }
                        }
                    } else {
                        for (int slot:outputs) {
                            if (remaining<=0) break;
                            ItemStack current=inv.getItem(slot);
                            if (current.isEmpty()||!filter.test(current)) continue;
                            int count=Math.min(current.getCount(),remaining);
                            ItemStack rest=remote.insert(current.copyWithCount(count),false);
                            int moved=Math.max(0,Math.min(count,count-rest.getCount()));
                            if (moved>0) {current.shrink(moved);remaining-=moved;inv.setChanged();}
                        }
                    }
                }
            }
        }
    }
}
