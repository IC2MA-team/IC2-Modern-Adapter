package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import com.shipovskijkorp.ic2modernadapter.energy.item.AttachedJetpackEnergy;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Unique;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Player.class)
public abstract class QuantumPlayerTickMixin {
    @Unique private ItemStack ic2ma$damagedChest = ItemStack.EMPTY;
    @Unique private long ic2ma$damagedChestCharge;

    @Inject(method = "hurtArmor", at = @At("HEAD"))
    private void ic2ma$captureAttachedPack(DamageSource source, float damage, CallbackInfo ci) {
        ic2ma$damagedChest = ItemStack.EMPTY;
        ic2ma$damagedChestCharge = 0;
        if ((Object) this instanceof ServerPlayer player) {
            ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
            if (chest.isDamageableItem() && AttachedJetpackEnergy.attached(chest)) {
                ic2ma$damagedChest = chest;
                ic2ma$damagedChestCharge = EuItemManager.stored(chest);
            }
        }
    }

    @Inject(method = "hurtArmor", at = @At("RETURN"))
    private void ic2ma$recoverAttachedPack(DamageSource source, float damage, CallbackInfo ci) {
        ItemStack before = ic2ma$damagedChest;
        long charge = ic2ma$damagedChestCharge;
        ic2ma$damagedChest = ItemStack.EMPTY;
        ic2ma$damagedChestCharge = 0;
        if ((Object) this instanceof ServerPlayer player && before != ItemStack.EMPTY && before.isEmpty()
                && player.getItemBySlot(EquipmentSlot.CHEST).isEmpty()) {
            ItemStack recovered = IC2Stacks.create("jetpack_electric");
            EuItemManager.charge(recovered, charge, Integer.MAX_VALUE, true, false);
            player.setItemSlot(EquipmentSlot.CHEST, recovered);
            player.getInventory().setChanged();
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void ic2ma$quantumTick(CallbackInfo ci) {
        if ((Object) this instanceof ServerPlayer player) QuantumMotion.serverTick(player);
    }
}
