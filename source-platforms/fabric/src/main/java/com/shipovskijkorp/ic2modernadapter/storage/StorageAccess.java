package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import java.util.Map;
import java.util.WeakHashMap;
import java.lang.ref.WeakReference;
import net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidStorage;
import net.fabricmc.fabric.api.transfer.v1.fluid.FluidVariant;
import net.fabricmc.fabric.api.transfer.v1.item.ItemStorage;
import net.fabricmc.fabric.api.transfer.v1.item.InventoryStorage;
import net.fabricmc.fabric.api.transfer.v1.storage.Storage;
import net.fabricmc.fabric.api.transfer.v1.storage.StorageUtil;
import net.fabricmc.fabric.api.transfer.v1.transaction.Transaction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;

public final class StorageAccess {
    private StorageAccess() {}
    // One snapshot participant per live tank so nested transactions cannot have divergent views.
    private static final Map<StorageEntityBase,WeakReference<FabricTankStorage>> TANKS=new WeakHashMap<>();
    private static synchronized FabricTankStorage tank(StorageEntityBase be) {
        var ref=TANKS.get(be); var tank=ref==null?null:ref.get();
        if (tank==null) {tank=new FabricTankStorage(be); TANKS.put(be,new WeakReference<>(tank));}
        return tank;
    }
    public static void register() {
        for (StorageSpec spec:StorageSpec.values()) {
            var type=IC2ContentRegistries.blockEntityType(spec.id).get();
            if (spec.box()) ItemStorage.SIDED.registerForBlockEntity((be,side)->
                    be instanceof StorageEntityBase s && !s.isRemoved()?InventoryStorage.of(s,side):null,type);
            else FluidStorage.SIDED.registerForBlockEntity((be,side)->
                    be instanceof StorageEntityBase s && !s.isRemoved()?tank(s):null,type);
        }
    }
    public static InteractionResult interact(UseOnContext ctx,StorageEntityBase be) {
        var item=ContainerItemContext.ofPlayerHand(ctx.getPlayer(),ctx.getHand()).find(FluidStorage.ITEM);
        if (item==null) return InteractionResult.PASS;
        if (!ctx.getLevel().isClientSide()) {
            var storage=tank(be);
            if (!move(item,storage)) move(storage,item);
        }
        return InteractionResult.sidedSuccess(ctx.getLevel().isClientSide());
    }
    private static boolean move(Storage<FluidVariant> from,Storage<FluidVariant> to) {
        try (Transaction tx=Transaction.openOuter()) {
            long moved=StorageUtil.move(from,to,v->true,Long.MAX_VALUE,tx);
            if (moved<=0 || moved%FabricTankStorage.UNIT!=0) return false;
            tx.commit(); return true;
        }
    }
}
