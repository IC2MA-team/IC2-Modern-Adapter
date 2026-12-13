package com.shipovskijkorp.ic2modernadapter.boat;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/** Uses the native boat mount, steering packets, interpolation and collision system. */
public class IndustrialBoat extends Boat {
    private final BoatKind kind;
    private boolean falling;
    private boolean powered;
    public IndustrialBoat(EntityType<? extends Boat> type, Level level, BoatKind kind) {
        super(type, level); this.kind=kind;
    }
    public BoatKind kind() { return kind; }
    @Override public Item getDropItem() { return IC2Stacks.create(kind.id).getItem(); }
    public boolean canBoost() {
        if(kind!=BoatKind.ELECTRIC || !(getControllingPassenger() instanceof Player p)) return false;
        return level().isClientSide() ? supply(p,true) : powered;
    }
    private static boolean supply(Player p,boolean simulate) {
        for (var slot : new EquipmentSlot[]{EquipmentSlot.FEET,EquipmentSlot.LEGS,EquipmentSlot.CHEST,EquipmentSlot.HEAD}) {
            ItemStack stack=p.getItemBySlot(slot);
            if(EuItemManager.discharge(stack,4,Integer.MAX_VALUE,true,true,true)!=4) continue;
            if(simulate) return true;
            if(EuItemManager.discharge(stack,4,Integer.MAX_VALUE,true,true,false)==4) {
                p.getInventory().setChanged(); return true;
            }
        }
        return false;
    }
    @Override public void tick() {
        if(kind==BoatKind.ELECTRIC) {
            clearFire();
            for(var rider:getIndirectPassengers()) rider.clearFire();
            if(!level().isClientSide()) powered=getControllingPassenger() instanceof Player p
                    && QuantumMotion.forwardHeld(p) && supply(p,false);
        }
        super.tick();
        if(kind==BoatKind.ELECTRIC) {
            clearFire();
            for(var rider:getIndirectPassengers()) rider.clearFire();
        }
    }
    // Vanilla drops wood and sticks for a destroyed falling boat. Substitute a single IC2 item.
    @Override protected void checkFallDamage(double dy, boolean ground, BlockState state, BlockPos pos) {
        boolean wasAlive=!isRemoved();
        falling=true;
        try { super.checkFallDamage(dy,ground,state,pos); }
        finally { falling=false; }
        if(wasAlive && isRemoved() && !level().isClientSide() && level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS))
            spawnAtLocation(IC2Stacks.create(kind.fallDrop));
    }
    @Override public ItemEntity spawnAtLocation(ItemLike item) { return falling ? null : super.spawnAtLocation(item); }
    @Override public ItemEntity spawnAtLocation(ItemLike item,int offset) { return falling ? null : super.spawnAtLocation(item,offset); }
    @Override public ItemEntity spawnAtLocation(ItemStack stack) { return falling ? null : super.spawnAtLocation(stack); }
    @Override public ItemEntity spawnAtLocation(ItemStack stack,float offset) { return falling ? null : super.spawnAtLocation(stack,offset); }
    @Override public ItemStack getPickResult() { return IC2Stacks.create(kind.id); }
}
