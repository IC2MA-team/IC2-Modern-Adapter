package com.shipovskijkorp.ic2modernadapter.generator;

import com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter;
import com.shipovskijkorp.ic2modernadapter.menu.GeneratorMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorMenu;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorPortMenu;
import com.shipovskijkorp.ic2modernadapter.reactor.*;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.item.v1.FabricItemStack;
import net.fabricmc.fabric.api.registry.FuelRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;

/** Fabric 1.21.1 registration and interaction glue for the loader-neutral Generator. */
public final class GeneratorPlatform {
    private static MenuType<GeneratorMenu> generatorMenu;
    private static MenuType<ReactorMenu> reactorMenu;
    private static MenuType<ReactorPortMenu> reactorPortMenu;
    public static MenuType<ReactorPortMenu> reactorPortMenuType() { return reactorPortMenu; }
    public static MenuType<ReactorMenu> reactorMenuType() { return reactorMenu; }

    public static void register() {
        reactorPortMenu = Registry.register(BuiltInRegistries.MENU, ResourceLocation.fromNamespaceAndPath(IC2ModernAdapter.MOD_ID, "reactor_fluid_port"),
                new MenuType<>((id, inv) -> new ReactorPortMenu(reactorPortMenuType(), id, inv), FeatureFlags.DEFAULT_FLAGS));
        reactorMenu = Registry.register(BuiltInRegistries.MENU, ResourceLocation.fromNamespaceAndPath(IC2ModernAdapter.MOD_ID, "nuclear_reactor"),
                new MenuType<>((id, inv) -> new ReactorMenu(reactorMenuType(), id, inv), FeatureFlags.DEFAULT_FLAGS));
        generatorMenu = Registry.register(
                BuiltInRegistries.MENU,
                ResourceLocation.fromNamespaceAndPath(IC2ModernAdapter.MOD_ID, "generator"),
                new MenuType<>((id, inventory) -> new GeneratorMenu(menuType(), id, inventory),
                        FeatureFlags.DEFAULT_FLAGS));
        GeneratorFuelHooks.install(
                stack -> {
                    Integer burn = FuelRegistry.INSTANCE.get(stack.getItem());
                    return burn == null ? 0 : burn;
                },
                GeneratorPlatform::vanillaCraftingRemainder,
                IC2VariantStacks::variantKey);
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (player.isShiftKeyDown()) {
                return InteractionResult.PASS;
            }
            var clicked = level.getBlockEntity(hit.getBlockPos());
            if (clicked instanceof ReactorPartBlockEntity port && port.isFluidPort()) {
                if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) serverPlayer.openMenu(port);
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            ReactorBlockEntityBase reactor = clicked instanceof ReactorBlockEntityBase core ? core : clicked instanceof ReactorPartBlockEntity part ? part.menuReactor() : null;
            if (reactor != null) {
                if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) serverPlayer.openMenu(reactor);
                return InteractionResult.sidedSuccess(level.isClientSide());
            }
            if (!(clicked instanceof GeneratorBlockEntityBase generator)) {
                return InteractionResult.PASS;
            }
            if (!level.isClientSide() && player instanceof ServerPlayer serverPlayer) {
                serverPlayer.openMenu(generator);
            }
            return InteractionResult.sidedSuccess(level.isClientSide());
        });
    }


    public static MenuType<GeneratorMenu> menuType() {
        if (generatorMenu == null) {
            throw new IllegalStateException("Generator menu requested before Fabric registration");
        }
        return generatorMenu;
    }

    private static ItemStack vanillaCraftingRemainder(ItemStack stack) {
        // FabricItemStack is injected onto every ItemStack and preserves stack-aware remainders.
        return ((FabricItemStack) (Object) stack).getRecipeRemainder();
    }

    private GeneratorPlatform() {
    }
}
