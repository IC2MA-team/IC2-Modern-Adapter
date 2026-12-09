package com.shipovskijkorp.ic2modernadapter.power;

import com.shipovskijkorp.ic2modernadapter.menu.PowerUnitMenu;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.world.inventory.MenuType;

/** Menus are registered only for power units that have an original interface. */
public final class PowerUnitPlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Map<PowerUnitSpec, Supplier<MenuType<PowerUnitMenu>>> TYPES = new EnumMap<>(PowerUnitSpec.class);
    static {
        for (PowerUnitSpec spec : PowerUnitSpec.values()) if (spec.hasMenu()) {
            TYPES.put(spec, MENUS.register(spec.id, (id, inv) -> new PowerUnitMenu(menuType(spec), id, inv, spec)));
        }
    }
    public static MenuType<PowerUnitMenu> menuType(PowerUnitSpec spec) { return TYPES.get(spec).get(); }
    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        PlatformEvents.onToolUse(ctx -> {
            var measured=com.shipovskijkorp.ic2modernadapter.kinetic.WindMeterItem.measureBlock(ctx);
            if(measured!=net.minecraft.world.InteractionResult.PASS) return measured;
            if(ctx.getPlayer()!=null && !ctx.getPlayer().isShiftKeyDown()
                    && ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof PowerUnitBlockEntityBase boiler
                    && boiler.spec()==PowerUnitSpec.BOILER) {
                var held=ctx.getItemInHand();var fuel=PowerUnitBlockEntityBase.containerFuel(held);
                if(fuel!=null && PowerFuel.forFluid(boiler.spec(),fuel.fluid())!=null) {
                    if(ctx.getLevel().isClientSide())return net.minecraft.world.InteractionResult.SUCCESS;
                    if(boiler.fill(fuel.fluid(),fuel.amount(),true)==fuel.amount()) {
                        boiler.fill(fuel.fluid(),fuel.amount(),false);
                        var player=ctx.getPlayer();
                        if(!player.getAbilities().instabuild) {
                            held.shrink(1);var remainder=fuel.remainder().copy();
                            if(held.isEmpty())player.setItemInHand(ctx.getHand(),remainder);
                            else if(!remainder.isEmpty()&&!player.getInventory().add(remainder))player.drop(remainder,false);
                        }
                    }
                    return net.minecraft.world.InteractionResult.CONSUME;
                }
            }
            if(ctx.getPlayer()==null || ctx.getPlayer().isShiftKeyDown()
                    || !(ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof PowerUnitBlockEntityBase unit)
                    || unit.spec()!=PowerUnitSpec.MANUAL_KU || ctx.getItemInHand().getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.tool.ClassicWrenchItem
                    || ctx.getItemInHand().getItem() instanceof com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricWrenchItem) return net.minecraft.world.InteractionResult.PASS;
            if(!ctx.getLevel().isClientSide() && ctx.getPlayer() instanceof net.minecraft.server.level.ServerPlayer player) unit.crank(player);
            return net.minecraft.world.InteractionResult.sidedSuccess(ctx.getLevel().isClientSide());
        });
        PlatformEvents.onBlockMenu(be -> be instanceof PowerUnitBlockEntityBase unit && unit.spec().hasMenu() ? unit : null);
    }
    private PowerUnitPlatform() {}
}
