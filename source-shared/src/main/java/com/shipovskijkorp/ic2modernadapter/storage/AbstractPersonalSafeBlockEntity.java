package com.shipovskijkorp.ic2modernadapter.storage;

import com.shipovskijkorp.ic2modernadapter.content.block.MachineFacingBlock;
import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The block entity deliberately exposes no Container or transfer capabilities. */
public abstract class AbstractPersonalSafeBlockEntity extends BlockEntity implements MenuProvider {
    private final PersonalSafeAccess access = new PersonalSafeAccess();
    private final Set<Player> viewers = new HashSet<>();
    private final SimpleContainer inventory = new SimpleContainer(StorageSpec.PERSONAL_SAFE.slots) {
        @Override public void setChanged() {
            super.setChanged();
            AbstractPersonalSafeBlockEntity.this.setChanged();
        }

        @Override public boolean stillValid(Player player) { return mayView(player); }
        @Override public void startOpen(Player player) {
            if (mayView(player) && viewers.add(player)) syncDoor();
        }
        @Override public void stopOpen(Player player) {
            if (viewers.remove(player)) syncDoor();
        }
    };
    private int door, previousDoor;

    protected AbstractPersonalSafeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    private boolean mayView(Player player) {
        if (!(player instanceof ServerPlayer serverPlayer) || level == null || isRemoved()
                || player.level() != level || level.getBlockEntity(worldPosition) != this || player.isSpectator()
                || player.distanceToSqr(worldPosition.getX()+.5, worldPosition.getY()+.5, worldPosition.getZ()+.5) > 64.0
                || player.getServer() == null) return false;
        var list = player.getServer().getPlayerList();
        return list.getPlayer(player.getUUID()) == serverPlayer
                && access.permits(player.getUUID(), list.isOp(player.getGameProfile()));
    }

    private boolean authorize(ServerPlayer player) {
        if (!mayView(player)) {
            if (access.owner() != null) player.displayClientMessage(
                    Component.translatable("ic2ma.personal_safe.owned", access.ownerName()), true);
            return false;
        }
        if (access.claim(player.getUUID(), player.getGameProfile().getName())) setChanged();
        return true;
    }

    final void openFor(ServerPlayer player) {
        if (authorize(player)) player.openMenu(this);
    }

    public final boolean mayWrenchRemove(ServerPlayer player) {
        boolean permitted = authorize(player);
        boolean empty = inventory.isEmpty();
        if (permitted && !empty)
            player.displayClientMessage(Component.translatable("ic2ma.personal_safe.not_empty"), true);
        return PersonalSafeAccess.canRemove(permitted, empty);
    }

    @Override public final boolean onlyOpCanSetNbt() { return true; }

    final int comparatorSignal() { return AbstractContainerMenu.getRedstoneSignalFromContainer(inventory); }

    @Override public final Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Override public final AbstractContainerMenu createMenu(int id, Inventory playerInventory, Player player) {
        if (!mayView(player) || access.owner() == null) return null;
        return new StorageMenu(StoragePlatform.type(StorageSpec.PERSONAL_SAFE), id, playerInventory,
                StorageSpec.PERSONAL_SAFE, inventory, new SimpleContainerData(2));
    }

    private void syncDoor() {
        if (level == null || level.isClientSide() || isRemoved() || level.getBlockEntity(worldPosition) != this) return;
        BlockState state = getBlockState();
        boolean open = !viewers.isEmpty();
        if (state.getValue(MachineFacingBlock.ACTIVE) == open) return;
        level.setBlock(worldPosition, state.setValue(MachineFacingBlock.ACTIVE, open), Block.UPDATE_CLIENTS);
        level.playSound(null, worldPosition, open ? SoundEvents.CHEST_OPEN : SoundEvents.CHEST_CLOSE,
                SoundSource.BLOCKS, 0.5F, 0.9F + level.random.nextFloat() * 0.1F);
    }

    final void tick() {
        if (level == null) return;
        if (level.isClientSide()) {
            previousDoor = door;
            door = getBlockState().getValue(MachineFacingBlock.ACTIVE) ? Math.min(10, door + 1) : Math.max(0, door - 1);
        } else if (getBlockState().getValue(MachineFacingBlock.ACTIVE) || !viewers.isEmpty()) {
            viewers.removeIf(player -> !mayView(player) || !(player.containerMenu instanceof StorageMenu menu)
                    || !menu.uses(inventory));
            syncDoor();
        }
    }

    public final float doorFraction(float tickDelta) { return Mth.lerp(tickDelta, previousDoor, door) / 10.0F; }

    protected final NonNullList<ItemStack> savedItems() {
        NonNullList<ItemStack> contents = NonNullList.withSize(inventory.getContainerSize(), ItemStack.EMPTY);
        for (int i = 0; i < contents.size(); i++) contents.set(i, inventory.getItem(i));
        return contents;
    }

    protected final void restoreItems(NonNullList<ItemStack> contents) {
        for (int i = 0; i < contents.size(); i++) inventory.setItem(i, contents.get(i));
    }

    protected final void saveOwner(CompoundTag tag) {
        if (access.owner() != null) {
            tag.putUUID("OwnerId", access.owner());
            tag.putString("OwnerName", access.ownerName());
        }
    }

    protected final void loadOwner(CompoundTag tag) {
        access.restore(tag.hasUUID("OwnerId") ? tag.getUUID("OwnerId") : null, tag.getString("OwnerName"));
    }
}
