package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.registry.IC2Stacks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public final class CropSeeds {
    private static final String KEY="crop_genome";
    public record Seed(CropKind kind,CropGenome genome,int scan) {}
    public static Seed read(ItemStack stack) {
        if (!IC2Stacks.path(stack).equals("crop_seed_bag")) return null;
        CompoundTag tag=IC2Stacks.electricData(stack).getCompound(KEY);
        CropKind kind=CropKind.byId(tag.getString("id"));
        if(kind==CropKind.EMPTY || kind==CropKind.WEED)return null;
        return new Seed(kind,new CropGenome(tag.getInt("growth"),tag.getInt("gain"),tag.getInt("resistance")),Math.max(0,Math.min(4,tag.getInt("scan"))));
    }
    public static ItemStack create(CropKind kind,CropGenome genome,int scan) {
        ItemStack stack=IC2Stacks.create("crop_seed_bag");
        write(stack,new Seed(kind,genome,scan));return stack;
    }
    public static void write(ItemStack stack,Seed seed) {
        CompoundTag top=IC2Stacks.electricData(stack), tag=new CompoundTag();
        tag.putString("id",seed.kind.id);tag.putInt("growth",seed.genome.growth());tag.putInt("gain",seed.genome.gain());tag.putInt("resistance",seed.genome.resistance());
        tag.putInt("scan",Math.max(0,Math.min(4,seed.scan)));top.put(KEY,tag);IC2Stacks.setElectricData(stack,top);
    }
    public static CropKind vanilla(ItemStack stack) {
        if(stack.isEmpty())return CropKind.EMPTY;
        String id=BuiltInRegistries.ITEM.getKey(stack.getItem()).toString();
        return switch(id){
            case "minecraft:blue_orchid","minecraft:allium","minecraft:azure_bluet","minecraft:red_tulip","minecraft:orange_tulip","minecraft:white_tulip","minecraft:pink_tulip","minecraft:oxeye_daisy"->CropKind.ROSE;
            default->CropKind.fromSeed(id);
        };
    }
    public static ItemStack item(String id,int amount) {
        ResourceLocation key=ResourceLocation.tryParse(id);
        return key==null||amount<=0?ItemStack.EMPTY:BuiltInRegistries.ITEM.getOptional(key).map(i->new ItemStack(i,amount)).orElse(ItemStack.EMPTY);
    }
    public static Component name(CropKind kind) {return Component.translatable("ic2ma.crop."+kind.id);}
    private CropSeeds() {}
}
