package com.shipovskijkorp.ic2modernadapter.reactor;
import com.shipovskijkorp.ic2modernadapter.platform.PlatformServices;
import net.minecraft.core.Direction;

/** Common upgrade-driven transfer policy, with native storage operations behind the bridge. */
final class ReactorPortPlatform {
    private ReactorPortPlatform() {}
    static void transfer(ReactorPartBlockEntity port, ReactorBlockEntityBase core, Direction side, boolean pulling, int rate) {
        var level = port.getLevel();
        if (level == null || rate <= 0) return;
        var target = port.getBlockPos().relative(side);
        var neighbor = level.getBlockEntity(target);
        if (neighbor != null && ReactorFluidAccess.resolve(neighbor) == core) return;
        var adjacent = PlatformServices.fluids(level, target, side.getOpposite());
        var own = ReactorPortStorage.own(port, core);
        if (adjacent == null || own == null) return;
        if (pulling) {
            adjacent.moveTo(own, fluid -> ReactorBlockEntityBase.coldFluid(ReactorFluidAccess.kind(fluid)), rate, false);
        } else {
            own.moveTo(adjacent, fluid -> fluid == ReactorFluidAccess.fluid(core.hotKind()), rate, false,
                    (fluid, amount) -> core.restoreHot(ReactorFluidAccess.kind(fluid), amount));
        }
    }
}
