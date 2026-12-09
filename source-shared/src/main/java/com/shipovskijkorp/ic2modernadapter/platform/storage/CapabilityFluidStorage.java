package com.shipovskijkorp.ic2modernadapter.platform.storage;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import net.minecraft.world.level.material.Fluid;

/** Shared Forge-family algorithm. Native fluid stacks are passed through unchanged,
 * except for copied amounts. No NBT or component conversion takes place. */
public final class CapabilityFluidStorage<F> implements FluidStorage {
    public interface Access<F> {
        Object identity();
        int tanks();
        F inTank(int tank);
        default F create(Fluid fluid,int amount) {return null;}
        boolean empty(F stack);
        Fluid fluid(F stack);
        int amount(F stack);
        F withAmount(F stack, int amount);
        F drain(F stack, boolean simulate);
        int fill(F stack, boolean simulate);
    }
    private final Access<F> access;
    public CapabilityFluidStorage(Access<F> access) { this.access = Objects.requireNonNull(access); }
    @Override public int insert(Fluid fluid,int maxMb,boolean simulate) {
        if(maxMb<=0||fluid==null)return 0;
        F stack=access.create(fluid,maxMb);
        return stack==null||access.empty(stack)?0:Math.max(0,Math.min(maxMb,access.fill(stack,simulate)));
    }
    @Override public int moveTo(FluidStorage destination, Predicate<Fluid> allowed, int maxMb, boolean simulate,
                                BiConsumer<Fluid, Integer> recoverOutput) {
        if (!(destination instanceof CapabilityFluidStorage<?> nativeDest) || maxMb <= 0
                || access.identity() == nativeDest.access.identity()) return 0;
        // Both endpoints are produced by the same loader's lookup in a given runtime.
        @SuppressWarnings("unchecked") Access<F> dest = (Access<F>) nativeDest.access;
        for (int i = 0; i < access.tanks(); i++) {
            F available = access.inTank(i);
            if (access.empty(available) || !allowed.test(access.fluid(available))) continue;
            F preview = access.drain(access.withAmount(available, Math.min(maxMb, access.amount(available))), true);
            if (access.empty(preview) || !allowed.test(access.fluid(preview))) continue;
            int accepted = Math.min(maxMb, Math.min(access.amount(preview), dest.fill(preview, true)));
            if (accepted <= 0) continue;
            if (simulate) return accepted;
            F drained = access.drain(access.withAmount(preview, accepted), false);
            if (access.empty(drained)) continue;
            int delivered = Math.max(0, Math.min(access.amount(drained), dest.fill(drained, false)));
            int remainder = access.amount(drained) - delivered;
            if (remainder > 0) {
                if (recoverOutput != null) recoverOutput.accept(access.fluid(drained), remainder);
                else access.fill(access.withAmount(drained, remainder), false);
            }
            return delivered;
        }
        return 0;
    }
}
