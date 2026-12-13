package com.shipovskijkorp.ic2modernadapter.reactor;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Applies the shared ray result through the game's explosion callbacks, not a second TNT blast. */
public final class ReactorMeltdown {
    private ReactorMeltdown() {}

    private static float resistance(ServerLevel level,BlockPos pos,BlockState state,Explosion event) {
        String key=com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state);
        if ("reinforced_stone".equals(key)) return 180;
        if ("reactor_vessel".equals(key)) return 90;
        ReactorStructure.Kind variant=ReactorStructure.kind(state);
        if (variant==ReactorStructure.Kind.HATCH||variant==ReactorStructure.Kind.FLUID_PORT||variant==ReactorStructure.Kind.REDSTONE_PORT) return 90;
        if (variant==ReactorStructure.Kind.CORE||variant==ReactorStructure.Kind.CHAMBER) return 10;
        return ReactorBlastPlatform.resistance(level,pos,state,event);
    }
    public static void detonate(ServerLevel level, ReactorBlockEntityBase reactor, List<BlockPos> chambers, float power) {
        detonate(level,Vec3.atCenterOf(reactor.getBlockPos()),reactor,chambers,power,false,.01F,null,null);
    }
    public static void heatBurst(ServerLevel level,BlockPos center,float power,float dropRate) {
        detonate(level,Vec3.atCenterOf(center),null,List.of(),power,true,dropRate,null,null);
    }
    /** A normal (not nuclear or heat) IC2 explosion at a projectile's precise position. */
    public static void laserBurst(ServerLevel level,Vec3 origin,Entity projectile,ServerPlayer owner) {
        detonate(level,origin,null,List.of(),5F,false,.85F,projectile,owner);
    }
    public static void explosiveBurst(ServerLevel level,Vec3 origin,float power,float dropRate,int radiation,Entity source,ServerPlayer actor) {
        detonate(level,origin,null,List.of(),power,false,dropRate,source,actor,60F,radiation);
    }
    private static void detonate(ServerLevel level,Vec3 origin,ReactorBlockEntityBase reactor,
                                 List<BlockPos> chambers,float power,boolean heat,float dropRate,Entity source,ServerPlayer actor) {
        detonate(level,origin,reactor,chambers,power,heat,dropRate,source,actor,ReactorBlast.LIMIT,0);
    }
    private static void detonate(ServerLevel level,Vec3 origin,ReactorBlockEntityBase reactor,
                                 List<BlockPos> chambers,float power,boolean heat,float dropRate,Entity source,ServerPlayer actor,float limit,int radiation) {
        BlockPos center=BlockPos.containing(origin.x,origin.y,origin.z);
        double ox=origin.x-center.getX(),oy=origin.y-center.getY(),oz=origin.z-center.getZ();
        Explosion event=new Explosion(level,source,origin.x,origin.y,origin.z,power,false,Explosion.BlockInteraction.DESTROY,new ArrayList<>());
        if (ReactorBlastPlatform.cancelled(level,event)) return;
        Set<BlockPos> core=new HashSet<>(chambers); if(reactor!=null) core.add(center);
        int range=ReactorBlast.range(power,limit);
        List<Entity> entities=new ArrayList<>(level.getEntities((Entity)null,new AABB(center).inflate(range),
                e -> e.isAlive() && !e.isSpectator() && (e instanceof LivingEntity||e instanceof ItemEntity)
                        && (actor==null || !(e instanceof Player target) || target==actor || actor.canHarmPlayer(target))));
        Map<Entity,ReactorBlast.Target> targets=new HashMap<>();
        for(Entity e:entities) targets.put(e,new ReactorBlast.Target(e.getX()-center.getX(),e.getY()-center.getY(),e.getZ()-center.getZ(),ox,oy,oz));
        BlockPos.MutableBlockPos cursor=new BlockPos.MutableBlockPos();
        var blast=new ReactorBlast(power,level.random.nextLong(),(x,y,z)-> {
            cursor.set(center.getX()+x,center.getY()+y,center.getZ()+z);
            if(level.isOutsideBuildHeight(cursor)||!level.hasChunkAt(cursor)||!level.getWorldBorder().isWithinBounds(cursor)) return ReactorBlast.STOP;
            if(core.contains(cursor)) return ReactorBlast.AIR;
            BlockState s=level.getBlockState(cursor);
            if(s.isAir()) return ReactorBlast.AIR;
            if(s.getDestroySpeed(level,cursor)<0) return ReactorBlast.STOP;
            if (s.is(Blocks.WATER) && ReactorBlast.usesSpecialWaterAbsorption(heat, reactor != null, radiation)) return 1.5F;
            float resist=resistance(level,cursor,s,event);
            if(!heat) return ReactorBlast.materialCost(resist);
            if(resist<0 || !Float.isFinite(resist)) return ReactorBlast.STOP;
            float cost=.5F+1.8F*(resist+4F);
            return cost>1000F?ReactorBlast.AIR:cost;
        },new ArrayList<>(targets.values()),ox,oy,oz,limit);
        Map<BlockPos,Boolean> affected=new HashMap<>();
        for(var hit:blast.trace()) affected.put(center.offset(hit.x(),hit.y(),hit.z()),hit.mayDrop());
        for(BlockPos p:core) affected.put(p,false);
        event.getToBlow().addAll(affected.keySet());
        ReactorBlastPlatform.detonate(level,event,entities,range*2.0);
        // A protection hook may remove either blocks or entities from these lists.
        Set<BlockPos> permitted=new HashSet<>(event.getToBlow());
        for(Entity e:new HashSet<>(entities)) {
            var target=targets.get(e);
            if(target==null||target.damage()<=0||!e.isAlive()) continue;
            e.hurt(level.damageSources().explosion(event),(float)target.damage());
            Vec3 delta=e.position().subtract(origin);
            if(delta.lengthSqr()>1e-8 && e.isAlive()) {
                Vec3 velocity=ReactorBlastPlatform.knockback(level,event,e,delta.normalize().scale(target.push()));
                e.setDeltaMovement(e.getDeltaMovement().add(velocity)); e.hurtMarked=true;
            }
        }
        // Clear only the doomed core, so no fuel/inventory is duplicated by onRemove.
        if(reactor!=null&&permitted.contains(center)&&level.getBlockEntity(center)==reactor) reactor.clearContent();
        for(BlockPos p:core) if(permitted.contains(p)&&level.hasChunkAt(p)) level.setBlockAndUpdate(p,Blocks.AIR.defaultBlockState());
        boolean drops=level.getGameRules().getBoolean(GameRules.RULE_DOBLOCKDROPS);
        List<BlockPos> ordered=new ArrayList<>(permitted);
        ordered.sort(Comparator.comparingInt((BlockPos p) -> p.getY()).thenComparingInt(p -> p.getZ()).thenComparingInt(p -> p.getX()));
        for(BlockPos p:ordered) {
            if(core.contains(p)||!level.hasChunkAt(p)||level.isOutsideBuildHeight(p)||!level.getWorldBorder().isWithinBounds(p)) continue;
            BlockState state=level.getBlockState(p);
            if(state.isAir()||state.getDestroySpeed(level,p)<0) continue;
            if(actor!=null && (!actor.mayBuild() || !level.mayInteract(actor,p) || !ToolInteractionPlatform.mayBreak(actor,p,state)
                    || level.getBlockState(p)!=state)) continue;
            ReactorBlastPlatform.breakBlock(level,p,state,event,drops&&affected.getOrDefault(p,false),dropRate);
        }
        if(radiation>0) {
            for(var mob:level.getEntitiesOfClass(net.minecraft.world.entity.Mob.class,new AABB(center).inflate(radiation),e->e.isAlive() && !com.shipovskijkorp.ic2modernadapter.content.item.armor.HazmatSuit.hasCompleteSuit(e))) {
                double distance=mob.position().distanceTo(origin);
                int hunger=(int)(120*(radiation-distance)), exposure=(int)(80*(radiation/3-distance));
                if(hunger>0) mob.addEffect(new net.minecraft.world.effect.MobEffectInstance(net.minecraft.world.effect.MobEffects.HUNGER,hunger,0));
                if(exposure>0) com.shipovskijkorp.ic2modernadapter.radiation.RadiationPlatform.applyTo(mob,exposure,0);
            }
        }
        if(power>0) {
            level.sendParticles(ParticleTypes.EXPLOSION_EMITTER,origin.x,origin.y,origin.z,1,0,0,0,0);
            ReactorBlastPlatform.playSound(level,center);
        }
    }
}
