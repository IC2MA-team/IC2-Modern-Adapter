package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.fluid.FluidReservoir;
import java.util.function.BiConsumer;
import java.util.function.IntSupplier;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

/** Transactional view of an existing machine-owned tank; no second copy of fluid state. */
public final class MachineTankView implements FluidReservoir {
    private final BlockEntity owner;
    private final int capacity;
    private final boolean input, output;
    private final Supplier<Fluid> fluid;
    private final IntSupplier amount;
    private final BiConsumer<Fluid,Integer> write;
    private final Predicate<Fluid> accepts;
    public MachineTankView(BlockEntity owner, int capacity, boolean input, boolean output,
            Supplier<Fluid> fluid, IntSupplier amount, BiConsumer<Fluid,Integer> write, Predicate<Fluid> accepts) {
        this.owner=owner;this.capacity=capacity;this.input=input;this.output=output;
        this.fluid=fluid;this.amount=amount;this.write=write;this.accepts=accepts;
    }
    @Override public Fluid fluid(){return amount()==0?Fluids.EMPTY:fluid.get();}
    @Override public CompoundTag variant(){return new CompoundTag();}
    @Override public int amount(){return amount.getAsInt();}
    @Override public int fluidCapacity(){return capacity;}
    @Override public boolean isRemoved(){return owner.isRemoved();}
    public boolean acceptsFluid(Fluid incoming,CompoundTag data){
        return input && !isRemoved() && incoming!=null && incoming!=Fluids.EMPTY && accepts.test(incoming) && data!=null && data.isEmpty();
    }
    @Override public int fill(Fluid incoming,CompoundTag data,int max,boolean simulate){
        if(!input||isRemoved()||max<=0||incoming==null||incoming==Fluids.EMPTY||!accepts.test(incoming)
                ||data==null||!data.isEmpty()||amount()>0&&fluid()!=incoming) return 0;
        int accepted=Math.min(max,capacity-amount());
        if(!simulate&&accepted>0) write.accept(incoming,amount()+accepted);
        return accepted;
    }
    @Override public int drain(Fluid requested,CompoundTag data,int max,boolean simulate){
        if(!output||isRemoved()||max<=0||amount()==0||requested!=null&&(requested!=fluid()||data==null||!data.isEmpty()))return 0;
        int drained=Math.min(max,amount());
        if(!simulate&&drained>0)write.accept(fluid(),amount()-drained);
        return drained;
    }
    @Override public Snapshot snapshot(){return new Snapshot(fluid(),variant(),amount());}
    @Override public void restore(Snapshot state){write.accept(state.fluid(),state.amount());}
    @Override public void fluidChanged(){owner.setChanged();}
    /** Best-effort native capability compensation for an output-only reservoir. */
    public void recover(Fluid incoming,int amount){
        if(output&&amount>0&&(amount()==0||fluid()==incoming)){
            write.accept(incoming,Math.min(capacity,amount()+amount));fluidChanged();
        }
    }
}
