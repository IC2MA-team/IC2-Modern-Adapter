package com.shipovskijkorp.ic2modernadapter.upgrade;

import com.shipovskijkorp.ic2modernadapter.energy.item.EuItemManager;
import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.ArmorVersionSupport;
import java.util.function.Predicate;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.ItemStack;

/** Filter stacks are snapshots, never real inventory items. Configuration lives on the upgrade. */
public final class UpgradeFilter {
    public static final int SIZE=9, SETTINGS=7;
    public static final String KEY="ic2ma_upgrade_filter";
    public static final int DAMAGE=0, ENERGY=1, DATA=2, DAMAGE_A=3, DAMAGE_B=4, ENERGY_A=5, ENERGY_B=6;
    private UpgradeFilter(){}
    public static CompoundTag read(ItemStack stack){return IC2Stacks.electricData(stack).getCompound(KEY);}
    public static int[] settings(CompoundTag tag){
        int[] values=new int[SETTINGS];int[] raw=tag.getIntArray("settings");
        for(int i=0;i<Math.min(raw.length,SETTINGS);i++) values[i]=Math.max(0,raw[i]);
        values[DAMAGE]=UpgradeFilterRules.mode(values[DAMAGE]);values[ENERGY]=UpgradeFilterRules.mode(values[ENERGY]);values[DATA]=UpgradeFilterRules.dataMode(values[DATA]);
        return values;
    }
    public static NonNullList<ItemStack> samples(CompoundTag tag,HolderLookup.Provider registries){
        var result=NonNullList.withSize(SIZE,ItemStack.EMPTY);
        FilterStackCodec.load(tag,result,registries);
        for(int i=0;i<SIZE;i++) if(!result.get(i).isEmpty()) result.set(i,result.get(i).copyWithCount(1));
        return result;
    }
    public static void write(ItemStack upgrade,NonNullList<ItemStack> samples,int[] settings,HolderLookup.Provider registries){
        CompoundTag tag=new CompoundTag();tag.putIntArray("settings",settings.clone());FilterStackCodec.save(tag,samples,registries);
        CompoundTag root=IC2Stacks.electricData(upgrade);root.put(KEY,tag);IC2Stacks.setElectricData(upgrade,root);
    }
    public static Predicate<ItemStack> predicate(ItemStack upgrade,HolderLookup.Provider registries){
        var tag=read(upgrade);var samples=samples(tag,registries);int[] opts=settings(tag);
        return stack -> {
            if(stack.isEmpty())return false;
            long damage=stack.getDamageValue(),energy=EuItemManager.stored(stack);
            if(opts[ENERGY]!=0&&EuItemManager.electric(stack)==null)return false;
            if(UpgradeFilterRules.numeric(opts[DAMAGE])&&!UpgradeFilterRules.matches(opts[DAMAGE],damage,0,opts[DAMAGE_A],opts[DAMAGE_B]))return false;
            if(UpgradeFilterRules.numeric(opts[ENERGY])&&!UpgradeFilterRules.matches(opts[ENERGY],energy,0,opts[ENERGY_A],opts[ENERGY_B]))return false;
            boolean hasSample=false;
            for(var sample:samples){
                if(sample.isEmpty())continue;hasSample=true;
                if(sample.getItem()!=stack.getItem())continue;
                if(opts[DAMAGE]==UpgradeFilterRules.SAMPLE&&damage!=sample.getDamageValue())continue;
                if(opts[ENERGY]==UpgradeFilterRules.SAMPLE&&(EuItemManager.electric(sample)==null||energy!=EuItemManager.stored(sample)))continue;
                if(opts[DATA]==UpgradeFilterRules.DATA_EXACT&&!ArmorVersionSupport.same(sample,stack))continue;
                if(opts[DATA]==UpgradeFilterRules.DATA_SUBSET&&!NbtUtils.compareNbt(FilterStackCodec.encode(sample,registries),FilterStackCodec.encode(stack,registries),true))continue;
                return true;
            }
            // No filter items normally means no transfers; numeric-only filtering is supported
            // when both conditions are explicitly configured, as in the reference implementation.
            return !hasSample&&UpgradeFilterRules.numeric(opts[DAMAGE])&&UpgradeFilterRules.numeric(opts[ENERGY]);
        };
    }
}
