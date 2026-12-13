package com.shipovskijkorp.ic2modernadapter.kinetic;

import com.shipovskijkorp.ic2modernadapter.content.item.EuElectricItem;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitBlockEntityBase;
import com.shipovskijkorp.ic2modernadapter.power.PowerUnitSpec;
import com.shipovskijkorp.ic2modernadapter.power.WindField;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public final class WindMeterItem extends EuElectricItem {
    public WindMeterItem(Properties p) { super("wind_meter", EuElectricItemSpec.WIND_METER, p.stacksTo(1)); }
    public static InteractionResult measureBlock(UseOnContext ctx) {
        if (!(ctx.getItemInHand().getItem() instanceof WindMeterItem) || ctx.getPlayer()==null || ctx.getPlayer().isShiftKeyDown()) return InteractionResult.PASS;
        if (!(ctx.getLevel().getBlockEntity(ctx.getClickedPos()) instanceof PowerUnitBlockEntityBase unit)
                || (unit.spec()!=PowerUnitSpec.WIND_KU && unit.spec()!=PowerUnitSpec.WIND)) return InteractionResult.PASS;
        if(!EuItemManager.canUse(ctx.getItemInHand(),50)) return InteractionResult.PASS;
        if(ctx.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        if(unit.spec()==PowerUnitSpec.WIND_KU && RotorSpec.of(unit.getItem(0))==null) {
            ctx.getPlayer().displayClientMessage(Component.translatable("ic2ma.wind_meter.info.rotor.none"),true); return InteractionResult.CONSUME;
        }
        if(unit.spec()==PowerUnitSpec.WIND_KU && unit.rotorStatus()==2) {
            ctx.getPlayer().displayClientMessage(Component.translatable("ic2ma.wind_meter.info.rotor.blocked"),true); return InteractionResult.CONSUME;
        }
        if(!EuItemManager.use(ctx.getItemInHand(),50,ctx.getPlayer())) return InteractionResult.FAIL;
        int obstacles=unit.windObstructions();
        float value=rounded(unit.effectiveWind());
        var message=unit.spec()==PowerUnitSpec.WIND_KU && obstacles==-1
                ? Component.translatable("ic2ma.wind_meter.info.blocked",RotorSpec.of(unit.getItem(0)).diameter*3)
                : obstacles==-2?Component.translatable("ic2ma.wind_meter.info.rotor.blocked")
                : value<=0?Component.translatable("ic2ma.wind_meter.info.obstructed",obstacles)
                : Component.translatable("ic2ma.wind_meter.info.effective",value);
        ctx.getPlayer().displayClientMessage(message,true);
        return InteractionResult.CONSUME;
    }
    @Override public InteractionResult useOn(UseOnContext ctx) { return measureBlock(ctx); }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand) {
        var stack=player.getItemInHand(hand);
        if(level.isClientSide()) return InteractionResultHolder.success(stack);
        if(!EuItemManager.use(stack,50,player)) return InteractionResultHolder.fail(stack);
        player.displayClientMessage(Component.translatable("ic2ma.wind_meter.info",rounded(WindField.sample(level,player.getY()))),true);
        return InteractionResultHolder.consume(stack);
    }
    private static float rounded(double x) { return Math.round(Math.max(0,x)*100)/100f; }
}
