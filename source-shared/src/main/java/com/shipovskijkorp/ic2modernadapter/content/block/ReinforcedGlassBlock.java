package com.shipovskijkorp.ic2modernadapter.content.block;

import com.shipovskijkorp.ic2modernadapter.registry.IC2VariantStacks;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

/** Transparent blast-resistant construction block; keeps the original single legacy subtype. */
public final class ReinforcedGlassBlock extends Block {
    public ReinforcedGlassBlock(Properties properties) {
        // MC 1.12 setResistance(180) stores 180*3 and reports that value divided by 5.
        super(properties.strength(5.0F, 108.0F).sound(SoundType.GLASS).noOcclusion()
                .isValidSpawn((state, level, pos, type) -> false)
                .isRedstoneConductor((state, level, pos) -> false)
                .isSuffocating((state, level, pos) -> false)
                .isViewBlocking((state, level, pos) -> false));
    }

    @Override
    public boolean skipRendering(BlockState state, BlockState adjacent, Direction face) {
        return adjacent.is(this) || super.skipRendering(state, adjacent, face);
    }

    @Override
    public float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) { return 1.0F; }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) { return true; }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(IC2VariantStacks.create("glass/reinforced"));
    }

    // The vanilla pick method changed BlockGetter to LevelReader in the modern family.
    public ItemStack getCloneItemStack(BlockGetter level, BlockPos pos, BlockState state) {
        return IC2VariantStacks.create("glass/reinforced");
    }
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return IC2VariantStacks.create("glass/reinforced");
    }
}
