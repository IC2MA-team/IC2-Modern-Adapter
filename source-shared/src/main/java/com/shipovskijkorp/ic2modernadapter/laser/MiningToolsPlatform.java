package com.shipovskijkorp.ic2modernadapter.laser;

import com.shipovskijkorp.ic2modernadapter.platform.registry.DeferredRegistry;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import com.shipovskijkorp.ic2modernadapter.scanner.OreScannerMenu;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.inventory.MenuType;

public final class MiningToolsPlatform {
    private static final MenuRegistrar MENUS = new MenuRegistrar();
    private static final Supplier<MenuType<OreScannerMenu>> SCANNER = MENUS.register("ore_scanner", OreScannerMenu::new);
    private static final DeferredRegistry<SoundEvent> SOUNDS = DeferredRegistry.create(Registries.SOUND_EVENT, "ic2ma");
    private static final Map<String, Supplier<SoundEvent>> SOUND_MAP = new LinkedHashMap<>();
    static {
        for (String id : new String[]{"ore_scanner", "laser_mining", "laser_low_focus", "laser_long_range", "laser_scatter", "laser_explosive"})
            SOUND_MAP.put(id, SOUNDS.register(id, () -> SoundEvent.createVariableRangeEvent(ResourceLocation.tryParse("ic2ma:" + id))));
    }
    private MiningToolsPlatform() {}
    public static void register(RegistryBinder binder) { MENUS.bind(binder); SOUNDS.bind(binder); }
    /** Replace the entity placeholder from NativeContent, rather than registering the ID twice. */
    public static EntityType<MiningLaserBolt> createLaserType() {
        return EntityType.Builder.<MiningLaserBolt>of(MiningLaserBolt::new, MobCategory.MISC)
                .sized(.8F, .8F).clientTrackingRange(10).updateInterval(5).noSave().noSummon().fireImmune().build("ic2ma:mining_laser");
    }
    @SuppressWarnings("unchecked")
    public static EntityType<MiningLaserBolt> laserType() {
        return (EntityType<MiningLaserBolt>) com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries.entityType("mining_laser").get();
    }
    public static MenuType<OreScannerMenu> scannerMenu() { return SCANNER.get(); }
    public static SoundEvent sound(String id) { return SOUND_MAP.get(id).get(); }
}
