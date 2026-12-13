package com.shipovskijkorp.ic2modernadapter.boat;

import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public final class IndustrialBoatItem extends LegacyTranslatedItem {
    private final BoatKind kind;
    public IndustrialBoatItem(BoatKind kind,Properties properties) {
        super(kind.id,kind.lavaSafe()?properties.fireResistant():properties); this.kind=kind;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        ItemStack held=player.getItemInHand(hand);
        if(player.isSpectator() || !player.mayBuild()) return InteractionResultHolder.pass(held);
        BlockHitResult hit=getPlayerPOVHitResult(level,player,ClipContext.Fluid.ANY);
        if(hit.getType()!=HitResult.Type.BLOCK) return InteractionResultHolder.pass(held);
        Vec3 eye=player.getEyePosition();
        for(Entity e:level.getEntities(player,player.getBoundingBox().expandTowards(player.getViewVector(1F).scale(5)).inflate(1),Entity::isPickable))
            if(e.getBoundingBox().inflate(e.getPickRadius()).contains(eye)) return InteractionResultHolder.pass(held);
        if(!level.mayInteract(player,hit.getBlockPos()) || !player.mayUseItemAt(hit.getBlockPos(),hit.getDirection(),held)) return InteractionResultHolder.fail(held);
        IndustrialBoat boat=VehicleExplosivePlatform.boatType(kind).create(level);
        if(boat==null) return InteractionResultHolder.fail(held);
        Vec3 at=hit.getLocation(); boat.setPos(at.x,at.y,at.z); boat.setYRot(player.getYRot());
        if(!level.noCollision(boat,boat.getBoundingBox().deflate(.1))) return InteractionResultHolder.fail(held);
        if(!level.isClientSide()) {
            if(!level.addFreshEntity(boat)) return InteractionResultHolder.fail(held);
            if(!player.getAbilities().instabuild) held.shrink(1);
            player.awardStat(net.minecraft.stats.Stats.ITEM_USED.get(this));
        }
        return InteractionResultHolder.sidedSuccess(held,level.isClientSide());
    }
}
