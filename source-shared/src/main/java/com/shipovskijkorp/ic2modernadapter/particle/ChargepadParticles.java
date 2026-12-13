package com.shipovskijkorp.ic2modernadapter.particle;

import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.Level;

/** Common particle identity; provider and sprite are client-only. */
public final class ChargepadParticles {
    private static Supplier<SimpleParticleType> type;
    private ChargepadParticles(){}
    public static void register(RegistryBinder binder){
        var registrar=binder.create(Registries.PARTICLE_TYPE,"ic2ma");
        type=registrar.register("chargepad",()->new SimpleParticleType(false) {});
        registrar.finish();
    }
    public static SimpleParticleType type(){return type.get();}
    public static void tick(Level level,BlockPos pos){
        if(!level.isClientSide()||level.random.nextInt(8)!=0)return;
        for(int i=0;i<20;i++)level.addParticle(type(),pos.getX()+level.random.nextFloat(),pos.getY()+.9+level.random.nextFloat(),pos.getZ()+level.random.nextFloat(),0,.1,0);
    }
}
