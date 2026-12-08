package com.shipovskijkorp.ic2modernadapter.generator;

import com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter;
import com.shipovskijkorp.ic2modernadapter.menu.GeneratorMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorPortMenu;
import com.shipovskijkorp.ic2modernadapter.reactor.*;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraftforge.common.ForgeHooks;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Forge-only registration and interaction glue for the loader-neutral Generator. */
public final class GeneratorPlatform {
    private static final DeferredRegister<MenuType<?>> MENUS =
            DeferredRegister.create(ForgeRegistries.MENU_TYPES, IC2ModernAdapter.MOD_ID);
    private static final RegistryObject<MenuType<GeneratorMenu>> GENERATOR_MENU = MENUS.register(
            "generator",
            () -> new MenuType<>((id, inventory) -> new GeneratorMenu(menuType(), id, inventory),
                    FeatureFlags.DEFAULT_FLAGS));

    private static final RegistryObject<MenuType<ReactorMenu>> REACTOR_MENU = MENUS.register("nuclear_reactor",
            () -> new MenuType<>((id, inv) -> new ReactorMenu(reactorMenuType(), id, inv), FeatureFlags.DEFAULT_FLAGS));
    private static final RegistryObject<MenuType<ReactorPortMenu>> REACTOR_PORT_MENU = MENUS.register("reactor_fluid_port",
            () -> new MenuType<>((id, inv) -> new ReactorPortMenu(reactorPortMenuType(), id, inv), FeatureFlags.DEFAULT_FLAGS));
    public static MenuType<ReactorPortMenu> reactorPortMenuType() { return REACTOR_PORT_MENU.get(); }
    public static MenuType<ReactorMenu> reactorMenuType() { return REACTOR_MENU.get(); }

    public static void register(IEventBus modEventBus) {
        MENUS.register(modEventBus);
        GeneratorFuelHooks.install(
                stack -> ForgeHooks.getBurnTime(stack, RecipeType.SMELTING),
                ForgeHooks::getCraftingRemainingItem,
                IC2VariantStacks::variantKey);
        MinecraftForge.EVENT_BUS.addListener(GeneratorPlatform::onRightClickBlock);
    }

    public static MenuType<GeneratorMenu> menuType() {
        return GENERATOR_MENU.get();
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getLevel().isClientSide()) {
            return;
        }
        // Original BlockTileEntity deliberately does not activate machine GUIs while sneaking.
        if (player.isShiftKeyDown()) {
            return;
        }
        var clicked = event.getLevel().getBlockEntity(event.getPos());
        if (clicked instanceof ReactorPartBlockEntity port && port.isFluidPort()) {
            player.openMenu(port);
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
            return;
        }
        ReactorBlockEntityBase reactor = clicked instanceof ReactorBlockEntityBase core ? core : clicked instanceof ReactorPartBlockEntity part ? part.menuReactor() : null;
        if (reactor != null) {
            player.openMenu(reactor);
            event.setCancellationResult(InteractionResult.CONSUME);
            event.setCanceled(true);
            return;
        }
        if (!(clicked instanceof GeneratorBlockEntityBase generator)) {
            return;
        }
        player.openMenu(generator);
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }

    private GeneratorPlatform() {
    }
}
