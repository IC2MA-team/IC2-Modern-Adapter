package com.shipovskijkorp.ic2modernadapter.explosive;
public final class ExplosiveBlock extends ExplosiveBlockBase {
    public ExplosiveBlock(Properties properties,ExplosiveKind kind) {super(properties,kind);}
    @Override public void onExplosionHit(net.minecraft.world.level.block.state.BlockState state,net.minecraft.world.level.Level level,
            net.minecraft.core.BlockPos pos,net.minecraft.world.level.Explosion explosion,
            java.util.function.BiConsumer<net.minecraft.world.item.ItemStack,net.minecraft.core.BlockPos> drops) {
        if(!ignite(level,pos,explosion.getIndirectSourceEntity(),true)) super.onExplosionHit(state,level,pos,explosion,drops);
    }
}
