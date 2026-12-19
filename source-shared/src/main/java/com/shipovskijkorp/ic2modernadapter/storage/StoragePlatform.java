package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import java.util.EnumMap;
import java.util.function.Supplier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.MenuType;

public final class StoragePlatform {
    private static final MenuRegistrar MENUS=new MenuRegistrar();
    private static final EnumMap<StorageSpec,Supplier<MenuType<StorageMenu>>> TYPES=new EnumMap<>(StorageSpec.class);
    static {
        for (StorageSpec spec : StorageSpec.values()) TYPES.put(spec,MENUS.register(spec.id,(id,inv)->new StorageMenu(type(spec),id,inv,spec)));
    }
    public static MenuType<StorageMenu> type(StorageSpec spec) { return TYPES.get(spec).get(); }
    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        PlatformEvents.onToolUse(ctx -> {
            var player=ctx.getPlayer(); var level=ctx.getLevel(); var pos=ctx.getClickedPos();
            if (level.getBlockState(pos).getBlock() instanceof PersonalSafeBlock) {
                if (player == null || player.isShiftKeyDown() || player.isSpectator()
                        || !level.mayInteract(player, pos)) return InteractionResult.PASS;
                var held = com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks.path(ctx.getItemInHand());
                if ("wrench_new".equals(held)) return InteractionResult.sidedSuccess(level.isClientSide());
                if (player instanceof net.minecraft.server.level.ServerPlayer server
                        && level.getBlockEntity(pos) instanceof AbstractPersonalSafeBlockEntity safe) safe.openFor(server);
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            if (player==null || player.isSpectator() || !level.mayInteract(player,pos)
                    || !player.mayUseItemAt(pos,ctx.getClickedFace(),ctx.getItemInHand())
                    || !(level.getBlockEntity(pos) instanceof StorageEntityBase storage)
                    || storage.spec().box() || !storage.spec().portable()) return InteractionResult.PASS;
            // Container interactions precede the menu, including a failed fill of an incompatible tank.
            if (com.shipovskijkorp.ic2modernadapter.fluid.FluidCellData.isFluidCell(ctx.getItemInHand())) {
                if (!level.isClientSide()) StorageCellInteraction.transfer(ctx,storage);
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            return StorageAccess.interact(ctx,storage);
        });
        PlatformEvents.onBlockMenu(be -> be instanceof StorageEntityBase storage ? storage : null);
    }
    private StoragePlatform() {}
}
