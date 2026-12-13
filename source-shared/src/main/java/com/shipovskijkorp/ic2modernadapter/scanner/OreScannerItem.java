package com.shipovskijkorp.ic2modernadapter.scanner;

import com.shipovskijkorp.ic2modernadapter.content.item.EuElectricItem;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.laser.MiningToolsPlatform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/** OD and OV scanners share the same ore classification and server-authoritative result menu. */
public final class OreScannerItem extends EuElectricItem {
    public OreScannerItem(String path, EuElectricItemSpec spec, Properties properties) {
        super(path, spec, properties.stacksTo(1));
        if (spec != EuElectricItemSpec.SCANNER && spec != EuElectricItemSpec.ADVANCED_SCANNER)
            throw new IllegalArgumentException("Not a scanner: " + spec);
    }

    public int getScanRange() { return spec() == EuElectricItemSpec.ADVANCED_SCANNER ? 12 : 6; }
    public int getScanCost() { return spec() == EuElectricItemSpec.ADVANCED_SCANNER ? 250 : 50; }

    /** The miner can use the same charged item to scan a single layer. */
    public int startLayerScan(ItemStack stack) {
        return stack.getItem() == this && EuItemManager.use(stack, getScanCost(), null) ? getScanRange() / 2 : 0;
    }

    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator()) return InteractionResultHolder.pass(stack);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        if (!(player instanceof ServerPlayer server) || !EuItemManager.use(stack, getScanCost(), player))
            return InteractionResultHolder.fail(stack);
        var results = OreScan.scan(server.serverLevel(), player.blockPosition(), getScanRange());
        server.openMenu(new SimpleMenuProvider((id, inv, p) -> new OreScannerMenu(id, inv, stack, results), stack.getHoverName()));
        level.playSound(null, player.blockPosition(), MiningToolsPlatform.sound("ore_scanner"), SoundSource.PLAYERS, 1, 1);
        return InteractionResultHolder.consume(stack);
    }
}
