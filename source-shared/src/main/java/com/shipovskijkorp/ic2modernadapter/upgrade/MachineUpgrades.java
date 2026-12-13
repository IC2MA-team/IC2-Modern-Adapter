package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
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
        UpgradeModifiers modifiers = new UpgradeModifiers();
        for (int i=first;i<first+size;i++) {
            ItemStack stack=inv.getItem(i);
            UpgradeKind kind=UpgradeKind.of(ContentIdentity.itemPath(stack));
            if (UpgradeProfiles.accepts(machine,kind) && UpgradeModifiers.affectsRates(kind))
                modifiers.add(kind, stack.getCount());
        }
        return modifiers.rates(ticks, demand, capacity, tier);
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
                    UpgradeItemTransfer.run(remote, inv, inputs, outputs, slotLimit, filter, kind.pulling(), module.getCount());
                }
            }
        }
    }
}
