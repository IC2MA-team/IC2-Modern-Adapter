package com.shipovskijkorp.ic2modernadapter.explosive;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EquipmentSlot;
import com.shipovskijkorp.ic2modernadapter.platform.events.PlatformEvents;
import com.shipovskijkorp.ic2modernadapter.platform.registry.MenuRegistrar;
import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import java.util.function.Supplier;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.Items;

public final class ExplosivePlatform {
    private static final MenuRegistrar MENUS=new MenuRegistrar();
    private static final Supplier<MenuType<NukeMenu>> NUKE=MENUS.register("nuke",NukeMenu::new);
    public static MenuType<NukeMenu> menuType() {return NUKE.get();}
    public static void register(RegistryBinder binder) {
        MENUS.bind(binder);
        PlatformEvents.onToolUse(ctx->{
            var level=ctx.getLevel();var player=ctx.getPlayer();var pos=ctx.getClickedPos();var stack=ctx.getItemInHand();
            if(!(level.getBlockState(pos).getBlock() instanceof ExplosiveBlockBase block) || player==null
                    || player.isSpectator() || !player.mayBuild() || !level.mayInteract(player,pos)
                    || !player.mayUseItemAt(pos,ctx.getClickedFace(),stack)) return InteractionResult.PASS;
            if(stack.is(Items.FLINT_AND_STEEL)||stack.is(Items.FIRE_CHARGE)) {
                if(level.isClientSide())return InteractionResult.SUCCESS;
                // The original consumes the ignition attempt even if an empty/disabled Nuke cannot prime.
                if(!player.getAbilities().instabuild) {
                    if(stack.is(Items.FIRE_CHARGE)) stack.shrink(1);
                    else ArmorVersionSupport.wear(stack, player,
                            ctx.getHand() == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND, 1);
                }
                block.ignite(level,pos,player,false);
                return InteractionResult.CONSUME;
            }
            return InteractionResult.PASS;
        });
        PlatformEvents.onBlockMenu(be->be instanceof NukeBlockEntityBase nuke?nuke:null);
        // This is the committed break event, after protection checks. Creative removal primes ITNT too.
        PlatformEvents.onHandledBlockBreak((player,pos,state)->!ToolInteractionPlatform.isPermissionQuery()
                && !player.isSpectator() && player.mayBuild() && player.level().mayInteract(player,pos)
                && state.getBlock() instanceof ExplosiveBlockBase block && block.kind().primesOnRemoval()
                && block.ignite(player.level(),pos,player,false));
    }
    private ExplosivePlatform() {}
}
