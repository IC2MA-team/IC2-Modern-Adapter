package com.shipovskijkorp.ic2modernadapter.laser;

import com.shipovskijkorp.ic2modernadapter.content.item.EuElectricItem;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuElectricItemSpec;
import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public final class MiningLaserItem extends EuElectricItem {
    private static final Vec3 UP = new Vec3(0, 1, 0);
    public MiningLaserItem(String path, Properties properties) {
        super(path, EuElectricItemSpec.MINING_LASER, properties.stacksTo(1).rarity(Rarity.UNCOMMON));
    }
    public static LaserMode mode(ItemStack stack) { return LaserMode.from(IC2Stacks.electricData(stack).getInt("laserSetting")); }
    public boolean cycleMode(ItemStack stack, Player player) {
        LaserMode next = LaserMode.from(mode(stack).ordinal() + 1);
        var data = IC2Stacks.electricData(stack);
        data.putInt("laserSetting", next.ordinal()); IC2Stacks.setElectricData(stack, data);
        player.displayClientMessage(Component.translatable("ic2ma.tooltip.mode", Component.translatable("ic2ma.tooltip.mode." + next.key)), true);
        return true;
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isSpectator() || mode(stack).blockAimed()) return InteractionResultHolder.pass(stack);
        if (level.isClientSide()) return InteractionResultHolder.success(stack);
        return fire(stack, player, null) ? InteractionResultHolder.consume(stack) : InteractionResultHolder.fail(stack);
    }
    @Override public InteractionResult useOn(UseOnContext ctx) {
        Player player = ctx.getPlayer();
        if (player == null || player.isSpectator()) return InteractionResult.PASS;
        if (ctx.getLevel().isClientSide()) return InteractionResult.SUCCESS;
        return fire(ctx.getItemInHand(), player, ctx.getClickedPos()) ? InteractionResult.CONSUME : InteractionResult.FAIL;
    }
    private static boolean fire(ItemStack stack, Player player, BlockPos aimed) {
        if (!(player instanceof ServerPlayer server)) return false;
        LaserMode mode = mode(stack);
        Vec3 look = player.getLookAngle().normalize(), start = player.getEyePosition();
        boolean vertical = Math.abs(look.y) >= Math.sqrt(.5);
        if (mode.blockAimed()) {
            if (aimed == null) return false;
            if (vertical && mode == LaserMode.HORIZONTAL) {
                player.displayClientMessage(Component.translatable("message.ic2ma.laser.steep"), true);
                return false;
            }
            if (vertical) {
                look = new Vec3(0, Math.copySign(1, look.y), 0);
                start = new Vec3(aimed.getX() + .5, start.y, aimed.getZ() + .5);
            } else {
                look = new Vec3(look.x, 0, look.z).normalize();
                start = new Vec3(start.x, aimed.getY() + .5, start.z);
            }
        }
        if (!EuItemManager.use(stack, mode.eu, player)) return false;
        if (mode == LaserMode.SCATTER) {
            Vec3 right = look.cross(UP);
            if (right.lengthSqr() < 1e-4) right = Vec3.directionFromRotation(0, player.getYRot() + 90);
            else right = right.normalize();
            Vec3 up = right.cross(look).normalize();
            for (int x = -2; x <= 2; x++) for (int y = -2; y <= 2; y++)
                shoot(server, mode, start, look.scale(8).add(right.scale(x)).add(up.scale(y)).normalize());
        } else if (mode == LaserMode.GRID) {
            Vec3 right = vertical ? new Vec3(1, 0, 0)
                    : player.getDirection().getAxis() == Direction.Axis.Z ? new Vec3(1, 0, 0) : new Vec3(0, 0, 1);
            Vec3 up = vertical ? new Vec3(0, 0, 1) : UP;
            for (int x = -1; x <= 1; x++) for (int y = -1; y <= 1; y++)
                shoot(server, mode, start.add(right.scale(x)).add(up.scale(y)), look);
        } else shoot(server, mode, start, look);
        server.serverLevel().playSound(null, player.blockPosition(), MiningToolsPlatform.sound(mode.sound), SoundSource.PLAYERS, 1, 1);
        return true;
    }
    private static void shoot(ServerPlayer player, LaserMode mode, Vec3 start, Vec3 direction) {
        MiningLaserBolt bolt = new MiningLaserBolt(MiningToolsPlatform.laserType(), player.serverLevel());
        bolt.launch(player, mode, start.add(direction.scale(.2)), direction);
        player.serverLevel().addFreshEntity(bolt);
    }
}
