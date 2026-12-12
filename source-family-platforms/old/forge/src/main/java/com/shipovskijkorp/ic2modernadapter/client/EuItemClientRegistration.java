package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.energy.item.*;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
@Mod.EventBusSubscriber(modid = com.shipovskijkorp.ic2modernadapter.IC2ModernAdapter.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class EuItemClientRegistration {
    @SubscribeEvent public static void setup(FMLClientSetupEvent event) { event.enqueueWork(EuItemClientRegistration::register); }
    public static void register() {
        for (var kind : com.shipovskijkorp.ic2modernadapter.upgrade.UpgradeKind.values()) {
            if (kind.directional()) ItemProperties.register(IC2ContentRegistries.item(kind.id).get(), new ResourceLocation("ic2ma", "upgrade_direction"),
                    (stack, level, entity, seed) -> {
                        int dir = com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks.electricData(stack).getByte("dir");
                        return dir >= 1 && dir <= 6 ? dir / 8.0F : 0F;
                    });
        }
        ItemProperties.register(IC2ContentRegistries.item("filled_fluid_cell").get(), new ResourceLocation("ic2ma", "fluid"),
                (stack, level, entity, seed) -> com.shipovskijkorp.ic2modernadapter.fluid.FluidCellModelPredicate.value(stack));
        ItemProperties.register(IC2ContentRegistries.item("nano_saber").get(), new ResourceLocation("ic2ma", "saber_active"), (stack, level, entity, seed) ->
                com.shipovskijkorp.ic2modernadapter.content.item.tool.ElectricMiningToolItem.active(stack) ? 1F : 0F);
        for (EuElectricItemSpec spec : EuElectricItemSpec.values()) {
            if (spec.isBattery()) ItemProperties.register(IC2ContentRegistries.item(spec.itemPath()).get(),
                    new ResourceLocation("ic2ma", "charge_level"), (stack, level, entity, seed) ->
                            EuChargeMath.modelLevel(EuItemManager.stored(stack), EuItemManager.capacity(stack)) / 4.0F);
        }
    }
    @SubscribeEvent public static void quantumColors(net.minecraftforge.client.event.RegisterColorHandlersEvent.Item event) {
        event.register((stack, index) -> index == 0 ? ((net.minecraft.world.item.DyeableLeatherItem) stack.getItem()).getColor(stack) : -1, IC2ContentRegistries.item("quantum_helmet").get(), IC2ContentRegistries.item("quantum_chestplate").get(), IC2ContentRegistries.item("quantum_leggings").get(), IC2ContentRegistries.item("quantum_boots").get());
    }
    private EuItemClientRegistration() {}
}
