package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.registry.IC2ContentRegistries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/** Construction foam cures into a wall or reinforced stone, retaining IC2's light-dependent timing. */
public class ConstructionFoamBlock extends Block {
    public ConstructionFoamBlock(Properties properties) {
        super(properties);
    }

    public static BlockState stateFor(String key) {
        return IC2ContentRegistries.block(key).get().defaultBlockState();
    }

    private static boolean reinforced(BlockState state) {
        return "reinforced_foam".equals(com.shipovskijkorp.ic2modernadapter.content.ContentIdentity.blockPath(state));
    }

    private static boolean harden(Level level, BlockPos pos, BlockState state) {
        return level.setBlock(pos, stateFor(reinforced(state) ? "reinforced_stone" : "light_gray_construction_foam_wall"), Block.UPDATE_ALL);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        int speed = level.getGameRules().getInt(GameRules.RULE_RANDOMTICKING);
        if (speed <= 0) return;
        int light = curingLight(level, pos);
        double chance = com.shipovskijkorp.ic2modernadapter.content.item.FoamRules.cureChance(light, reinforced(state)) * 4096.0 / speed;
        if (random.nextDouble() < chance) harden(level, pos, state);
    }

    public static int curingLight(Level level, BlockPos pos) {
        int light = level.getMaxLocalRawBrightness(pos);
        for (Direction side : Direction.values()) {
            light = Math.max(light, level.getMaxLocalRawBrightness(pos.relative(side)));
        }
        return light;
    }

    protected boolean trySand(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player) {
        if (!stack.is(Items.SAND) && !stack.is(Items.RED_SAND)) return false;
        if (player.isSpectator() || !player.mayBuild() || !level.mayInteract(player, pos)) return false;
        if (level.isClientSide()) return true;
        if (!harden(level, pos, state)) return false;
        if (!player.getAbilities().instabuild) stack.shrink(1);
        return true;
    }
}
