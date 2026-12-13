package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.power.PowerUnitBlockEntityBase;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import com.shipovskijkorp.ic2modernadapter.power.TeleporterAccess;
import net.minecraft.server.level.ServerLevel;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

/** Select one teleporter, then link it bidirectionally with another in the same dimension. */
public final class FrequencyTransmitterItem extends LegacyTranslatedItem {
    public FrequencyTransmitterItem(Properties properties){super("frequency_transmitter",properties.stacksTo(1));}
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        var held=player.getItemInHand(hand);var tag=IC2Stacks.electricData(held);
        if(!tag.getBoolean("targetSet"))return InteractionResultHolder.pass(held);
        if(!level.isClientSide()){
            tag.remove("targetSet");tag.remove("targetX");tag.remove("targetY");tag.remove("targetZ");tag.remove("targetDimension");
            IC2Stacks.setElectricData(held,tag);player.getInventory().setChanged();message(player,"unlinked");
        }
        return InteractionResultHolder.sidedSuccess(held,level.isClientSide());
    }
    @Override public InteractionResult useOn(UseOnContext ctx){
        var level=ctx.getLevel();var player=ctx.getPlayer();var pos=ctx.getClickedPos();var stack=ctx.getItemInHand();
        if(player==null||player.isSpectator()||!player.mayBuild()||!level.mayInteract(player,pos)||!player.mayUseItemAt(pos,ctx.getClickedFace(),stack))return InteractionResult.PASS;
        if(!TeleporterAccess.isTeleporter(level.getBlockState(pos)))return InteractionResult.PASS;
        // Consume the click on both sides, even if the client block entity has not arrived yet.
        if(level.isClientSide())return InteractionResult.SUCCESS;
        if(!(level instanceof ServerLevel server))return InteractionResult.FAIL;
        if(!(level.getBlockEntity(pos) instanceof PowerUnitBlockEntityBase unit)||unit.spec()!=PowerUnitSpec.TELEPORTER){
            message(player,"unavailable");return InteractionResult.CONSUME;
        }
        var tag=IC2Stacks.electricData(stack);String dimension=level.dimension().location().toString();
        if(!tag.getBoolean("targetSet")||!dimension.equals(tag.getString("targetDimension"))){
            tag.putBoolean("targetSet",true);tag.putInt("targetX",pos.getX());tag.putInt("targetY",pos.getY());tag.putInt("targetZ",pos.getZ());tag.putString("targetDimension",dimension);
            IC2Stacks.setElectricData(stack,tag);player.getInventory().setChanged();message(player,"selected");return InteractionResult.CONSUME;
        }
        BlockPos first=new BlockPos(tag.getInt("targetX"),tag.getInt("targetY"),tag.getInt("targetZ"));
        if(first.equals(pos)){message(player,"self");return InteractionResult.CONSUME;}
        if(!TeleporterAccess.validPosition(server,first)||!level.mayInteract(player,first)||!player.mayUseItemAt(first,ctx.getClickedFace(),stack)){message(player,"unavailable");return InteractionResult.CONSUME;}
        var other=TeleporterAccess.resolve(server,first);
        if(other==null){
            tag.remove("targetSet");tag.remove("targetX");tag.remove("targetY");tag.remove("targetZ");tag.remove("targetDimension");
            IC2Stacks.setElectricData(stack,tag);player.getInventory().setChanged();message(player,"unavailable");return InteractionResult.CONSUME;
        }
        if(first.equals(unit.teleportTarget())&&pos.equals(other.teleportTarget())){message(player,"unchanged");return InteractionResult.CONSUME;}
        unit.setTeleportTarget(first);other.setTeleportTarget(pos);message(player,"linked");return InteractionResult.CONSUME;
    }
    private static void message(Player player,String key){player.displayClientMessage(Component.translatable("message.ic2ma.frequency_transmitter."+key),true);}
}
