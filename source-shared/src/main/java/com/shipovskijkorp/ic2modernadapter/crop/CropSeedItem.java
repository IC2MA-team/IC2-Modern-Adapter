package com.shipovskijkorp.ic2modernadapter.crop;

import com.shipovskijkorp.ic2modernadapter.content.item.LegacyTranslatedItem;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class CropSeedItem extends LegacyTranslatedItem {
    public CropSeedItem(Properties properties){super("crop_seed_bag",properties.stacksTo(1));}
    @Override public Component getName(ItemStack stack){
        var seed=CropSeeds.read(stack);
        String key="ic2ma.crop.seeds";
        if(seed!=null&&seed.scan()>0&&seed.kind().family.equals("tree")){
            key=switch(seed.kind()){case OAK_SAPLING,DARK_OAK_SAPLING->"ic2ma.crop.acorns";case SPRUCE_SAPLING->"ic2ma.crop.pine_cones";case BIRCH_SAPLING->"ic2ma.crop.catkins";default->"ic2ma.crop.seedling";};
        }
        return Component.translatable(key,seed==null||seed.scan()==0?Component.translatable("ic2ma.crop.unknown"):CropSeeds.name(seed.kind()));
    }
}
