package com.shipovskijkorp.ic2modernadapter.content.item;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import com.shipovskijkorp.ic2modernadapter.content.item.tool.ToolInteractionPlatform;
import com.shipovskijkorp.ic2modernadapter.energy.net.EuNetwork;
import com.shipovskijkorp.ic2modernadapter.energy.storage.AbstractEuStorageBlockEntity;
import com.shipovskijkorp.ic2modernadapter.energy.storage.EuStorageSpec;
import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;

/** In-place upgrade preserves the MFE inventory, charge, orientation and redstone mode. */
public final class MfsuUpgradeKitItem extends LegacyTranslatedItem {
    public MfsuUpgradeKitItem(Properties properties) { super("mfsu_upgrade_kit",properties); }
    public static EuStorageSpec target(EuStorageSpec source) {
        return source == null ? null : EuStorageSpec.fromBlockEntityPath(
                com.shipovskijkorp.ic2modernadapter.energy.storage.MfsuUpgradeRules.targetPath(source.contentPath()));
    }
    @Override public InteractionResult useOn(UseOnContext context) {
        var level = context.getLevel(); var pos = context.getClickedPos(); var player = context.getPlayer();
        var before = level.getBlockState(pos); var target = target(EuStorageSpec.fromBlockState(before));
        if (target == null || player == null || player.isSpectator() || !player.mayBuild()
                || !level.mayInteract(player,pos) || !player.mayUseItemAt(pos,context.getClickedFace(),context.getItemInHand())) return InteractionResult.PASS;
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        if (!(player instanceof ServerPlayer server) || !ToolInteractionPlatform.mayDismantle(server,pos,before)
                || !(level.getBlockEntity(pos) instanceof AbstractEuStorageBlockEntity old) || target(old.spec()) != target) return InteractionResult.FAIL;
        var replacement = IC2ContentRegistries.block(target.contentPath()).get().defaultBlockState()
                .setValue(MachineFacingBlock.FACING,before.getValue(MachineFacingBlock.FACING))
                .setValue(MachineFacingBlock.ACTIVE,before.getValue(MachineFacingBlock.ACTIVE));
        long energy = old.getEuStored(); int mode = old.getRedstoneMode();
        ItemStack[] inventory = new ItemStack[old.getContainerSize()];
        for (int i=0;i<inventory.length;i++) inventory[i] = old.getItem(i).copy();
        old.clearContent(); // MachineCarrierBlock.onRemove would otherwise drop the old slots.
        if (!level.setBlock(pos,replacement,Block.UPDATE_CLIENTS)) {
            restore(old,energy,mode,inventory);
            return InteractionResult.FAIL;
        }
        if (!(level.getBlockEntity(pos) instanceof AbstractEuStorageBlockEntity upgraded) || upgraded.spec() != target) {
            // Fail closed; restore original storage and contents, or return the contents if a foreign hook interfered.
            level.setBlock(pos,before,Block.UPDATE_CLIENTS);
            if (level.getBlockEntity(pos) instanceof AbstractEuStorageBlockEntity restored && restored.spec() == old.spec()) restore(restored,energy,mode,inventory);
            else {
                ItemStack drop = new ItemStack(before.getBlock());
                com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks.setBlockEntityEnergy(drop,energy);
                // Never drop a second storage block while a replacement still exists.
                if (level.isEmptyBlock(pos) || (level.getBlockState(pos).is(before.getBlock()) && level.removeBlock(pos,false)))
                    Block.popResource(level,pos,drop);
                for (ItemStack stack : inventory) if (!stack.isEmpty()) Block.popResource(level,pos,stack);
            }
            EuNetwork.invalidate(level,pos);
            level.updateNeighborsAt(pos,level.getBlockState(pos).getBlock());
            return InteractionResult.FAIL;
        }
        restore(upgraded,energy,mode,inventory);
        EuNetwork.invalidate(level,pos);
        level.updateNeighborsAt(pos,replacement.getBlock());
        level.updateNeighbourForOutputSignal(pos,replacement.getBlock());
        if (!player.getAbilities().instabuild) context.getItemInHand().shrink(1);
        return InteractionResult.CONSUME;
    }
    private static void restore(AbstractEuStorageBlockEntity entity,long energy,int mode,ItemStack[] inventory) {
        entity.setStoredEnergyFromItem(energy);
        entity.setRedstoneModeForUpgrade(mode);
        for (int i=0;i<inventory.length;i++) entity.setItem(i,inventory[i]);
        entity.setChanged();
    }
}
