package com.shipovskijkorp.ic2modernadapter.mixin;
import com.shipovskijkorp.ic2modernadapter.explosive.ExplosiveBlockBase;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Explosion.class)
public abstract class ExplosiveChainMixin {
    @Shadow @Final private Level level;
    @Inject(method="finalizeExplosion",at=@At("HEAD"))
    private void ic2ma$primeBeforeRemoval(boolean particles,CallbackInfo ci) {
        if(level.isClientSide())return;
        Explosion explosion=(Explosion)(Object)this;
        // KEEP explosions must not prime blocks. The native list is empty for such explosions in normal gameplay.
        if(!explosion.interactsWithBlocks()) return;
        var positions=explosion.getToBlow();
        for(var pos:java.util.List.copyOf(positions)) if(level.hasChunkAt(pos)&&ExplosiveBlockBase.chain(level,pos,explosion)) positions.remove(pos);
    }
}
