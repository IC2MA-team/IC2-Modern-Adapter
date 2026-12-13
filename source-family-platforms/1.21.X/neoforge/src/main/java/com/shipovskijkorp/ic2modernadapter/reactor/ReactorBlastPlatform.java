package com.shipovskijkorp.ic2modernadapter.reactor;

import net.neoforged.neoforge.event.EventHooks;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import java.util.List;

/** Version-specific explosion events and block callbacks. */
final class ReactorBlastPlatform {
    private ReactorBlastPlatform() {}
    static boolean cancelled(ServerLevel level,Explosion explosion) { return EventHooks.onExplosionStart(level,explosion); }
    static void detonate(ServerLevel level,Explosion explosion,List<Entity> entities,double diameter) { EventHooks.onExplosionDetonate(level,explosion,entities,diameter); }
    static Vec3 knockback(ServerLevel level,Explosion explosion,Entity entity,Vec3 velocity) { return EventHooks.getExplosionKnockback(level,explosion,entity,velocity); }
    static float resistance(ServerLevel level,BlockPos pos,BlockState state,Explosion explosion) { return state.getExplosionResistance(level,pos,explosion); }
    static void playSound(ServerLevel level,BlockPos pos) { level.playSound(null,pos,SoundEvents.GENERIC_EXPLODE.value(),SoundSource.BLOCKS,4F,.7F); }
    static void breakBlock(ServerLevel level,BlockPos pos,BlockState state,Explosion explosion,boolean drops,float dropRate) {
        if(com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveBlockBase.chain(level,pos,explosion)) return;
        state.onExplosionHit(level,pos,explosion,(stack,at)-> {
            if (drops && level.random.nextFloat()<dropRate) Block.popResource(level,at,stack);
        });
    }
}
