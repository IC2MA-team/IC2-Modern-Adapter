package com.shipovskijkorp.ic2modernadapter.reactor;

import com.shipovskijkorp.ic2modernadapter.energy.api.IEuEnergyStorage;
import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import com.shipovskijkorp.ic2modernadapter.menu.ReactorPortMenu;
import com.shipovskijkorp.ic2modernadapter.generator.GeneratorPlatform;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/** Chambers and vessel ports are views of a reactor, never separate inventories or generators. */
public class ReactorPartBlockEntity extends BlockEntity implements WorldlyContainer, IEuEnergyStorage, MenuProvider {
    private final int variant;
    private final SimpleContainer upgrades = new SimpleContainer(1) {
        @Override public void setChanged() { super.setChanged(); ReactorPartBlockEntity.this.setChanged(); }
        @Override public boolean stillValid(Player player) { return ReactorPartBlockEntity.this.portValid(player); }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return slot == 0 && upgradeSpec(stack) != null; }
    };
    public ReactorPartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type,pos,state); variant = ReactorStructure.variant(state);
    }
    private long lastLookup = Long.MIN_VALUE;
    private ReactorBlockEntityBase cachedCore;
    public ReactorBlockEntityBase reactor() {
        if (level == null) return null;
        long now = level.getGameTime();
        if (variant == ReactorStructure.CHAMBER) {
            if (lastLookup != now || cachedCore != null && cachedCore.isRemoved()) {
                cachedCore = ReactorStructure.adjacentCore(level,worldPosition);
                lastLookup = now;
            }
            return cachedCore;
        }
        if (!level.hasChunksAt(worldPosition.offset(-2,-2,-2),worldPosition.offset(2,2,2))) {
            cachedCore = null; lastLookup = now; return null;
        }
        // A linked fluid reactor already validates its complete casing every reactor cycle.
        // Reuse that result; otherwise each port would repeat the entire 98-block shell scan.
        if (cachedCore != null && !cachedCore.isRemoved() && cachedCore.fluidMode()
                && level.getBlockEntity(cachedCore.getBlockPos()) == cachedCore) return cachedCore;
        if (cachedCore != null || lastLookup != now) {
            cachedCore = ReactorStructure.wallCore(level,worldPosition);
            lastLookup = now;
        }
        return cachedCore;
    }
    public boolean isFluidPort() { return variant == ReactorStructure.FLUID_PORT; }
    public ReactorBlockEntityBase menuReactor() { return inventoryReactor(); }
    public static ReactorPortUpgrade upgradeSpec(ItemStack stack) {
        if (!"upgrade".equals(ReactorStacks.path(stack))) return null;
        return ReactorPortUpgrade.of(IC2VariantStacks.variantKey(stack), stack.getCount(), IC2VariantStacks.electricData(stack).getByte("dir"));
    }
    public SimpleContainer upgrades() { return upgrades; }
    private boolean portValid(Player player) {
        return isFluidPort() && level != null && level.getBlockEntity(worldPosition) == this
                && player.distanceToSqr(worldPosition.getX()+.5, worldPosition.getY()+.5, worldPosition.getZ()+.5) <= 64;
    }
    @Override public Component getDisplayName() { return Component.translatable("ic2.te.reactor_fluid_port"); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return isFluidPort() ? new ReactorPortMenu(GeneratorPlatform.reactorPortMenuType(), id, inv, upgrades) : null;
    }
    public ReactorBlockEntityBase inventoryReactor() {
        ReactorBlockEntityBase core = reactor();
        return variant == ReactorStructure.CHAMBER || variant == ReactorStructure.HATCH && core != null && core.fluidMode() ? core : null;
    }
    public ReactorBlockEntityBase fluidReactor() {
        ReactorBlockEntityBase r = variant == ReactorStructure.CHAMBER || variant == ReactorStructure.FLUID_PORT ? reactor() : null;
        return r != null && r.fluidMode() ? r : null;
    }
    public void serverTick() {
        if (level == null || level.isClientSide()) return;
        if (isFluidPort()) {
            ReactorPortUpgrade upgrade = upgradeSpec(upgrades.getItem(0));
            if (upgrade != null) {
                ReactorBlockEntityBase core = fluidReactor();
                if (core != null) for (Direction side : Direction.values()) {
                    if (upgrade.allows(side.get3DDataValue()) && level.hasChunkAt(worldPosition.relative(side)))
                        ReactorPortPlatform.transfer(this, core, side, upgrade.pulling(), upgrade.rate());
                }
            }
            return;
        }
        if (variant != ReactorStructure.CHAMBER || level.getGameTime() % 20 != 0) return;
        if (!level.hasChunksAt(worldPosition.offset(-1,-1,-1),worldPosition.offset(1,1,1))) return;
        if (reactor() == null) {
            ItemStack drop = IC2VariantStacks.create("te/reactor_chamber");
            level.setBlockAndUpdate(worldPosition, Blocks.AIR.defaultBlockState());
            Containers.dropItemStack(level,worldPosition.getX()+.5,worldPosition.getY()+.5,worldPosition.getZ()+.5,drop);
        }
    }
    @Override public int getContainerSize() { return variant == ReactorStructure.CHAMBER || variant == ReactorStructure.HATCH ? ReactorBlockEntityBase.SIZE : 0; }
    @Override public boolean isEmpty() { var r = inventoryReactor(); return r == null || r.isEmpty(); }
    @Override public ItemStack getItem(int slot) { var r = inventoryReactor(); return r == null ? ItemStack.EMPTY : r.getItem(slot); }
    @Override public ItemStack removeItem(int slot,int count) { var r = inventoryReactor(); return r == null ? ItemStack.EMPTY : r.removeItem(slot,count); }
    @Override public ItemStack removeItemNoUpdate(int slot) { var r = inventoryReactor(); return r == null ? ItemStack.EMPTY : r.removeItemNoUpdate(slot); }
    @Override public void setItem(int slot,ItemStack stack) { var r = inventoryReactor(); if (r != null) r.setItem(slot,stack); }
    @Override public void clearContent() { var r = inventoryReactor(); if (r != null) r.clearContent(); }
    @Override public int getMaxStackSize() { return 1; }
    @Override public boolean stillValid(Player player) { var r = inventoryReactor(); return r != null && r.stillValid(player); }
    @Override public boolean canPlaceItem(int slot,ItemStack stack) { var r = inventoryReactor(); return r != null && r.canPlaceItem(slot,stack); }
    @Override public int[] getSlotsForFace(Direction side) { var r = inventoryReactor(); return r == null ? new int[0] : r.getSlotsForFace(side); }
    @Override public boolean canPlaceItemThroughFace(int slot,ItemStack stack,@Nullable Direction side) { var r = inventoryReactor(); return r != null && r.canPlaceItemThroughFace(slot,stack,side); }
    @Override public boolean canTakeItemThroughFace(int slot,ItemStack stack,Direction side) { var r = inventoryReactor(); return r != null && r.canTakeItemThroughFace(slot,stack,side); }
    @Override public long getEuStored() { return 0; }
    @Override public long getEuCapacity() { return 0; }
    @Override public int getSinkTier() { return 0; }
    @Override public int getSourceTier() { return ReactorBlockEntityBase.TIER; }
    @Override public long insertEu(long amount,Direction side,boolean simulate) { return 0; }
    @Override public long extractEu(long amount,Direction side,boolean simulate) { return 0; }
    @Override public boolean canInsert(Direction side) { return false; }
    @Override public boolean canExtract(Direction side) { var r = variant == ReactorStructure.CHAMBER ? reactor() : null; return r != null && r.canExtract(side); }
}
