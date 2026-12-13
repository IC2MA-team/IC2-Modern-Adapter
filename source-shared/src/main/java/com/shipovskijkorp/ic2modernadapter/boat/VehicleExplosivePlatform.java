package com.shipovskijkorp.ic2modernadapter.boat;

import com.shipovskijkorp.ic2modernadapter.explosive.IndustrialPrimedExplosive;
import com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveKind;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public final class VehicleExplosivePlatform {
    private VehicleExplosivePlatform() {}
    public static EntityType<?> entityType(String path) {
        BoatKind boat=BoatKind.find(path);
        if(boat!=null) {
            var builder=EntityType.Builder.<IndustrialBoat>of((type,level)->new PlatformIndustrialBoat(type,level,boat),MobCategory.MISC)
                    .sized(1.375F,.5625F).clientTrackingRange(10).updateInterval(3);
            if(boat.lavaSafe()) builder.fireImmune();
            return builder.build("ic2ma:"+path);
        }
        ExplosiveKind explosive=ExplosiveKind.find(path);
        if(explosive!=null) return EntityType.Builder.<IndustrialPrimedExplosive>of((type,level)->new IndustrialPrimedExplosive(type,level,explosive),MobCategory.MISC)
                .sized(.98F,.98F).clientTrackingRange(10).updateInterval(5).fireImmune().build("ic2ma:"+path);
        return null;
    }
    @SuppressWarnings("unchecked") public static EntityType<IndustrialBoat> boatType(BoatKind kind) {
        return (EntityType<IndustrialBoat>)IC2ContentRegistries.entityType(kind.id).get();
    }
    @SuppressWarnings("unchecked") public static EntityType<IndustrialPrimedExplosive> explosiveType(ExplosiveKind kind) {
        return (EntityType<IndustrialPrimedExplosive>)IC2ContentRegistries.entityType(kind.id).get();
    }
}
