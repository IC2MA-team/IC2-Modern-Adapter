package com.shipovskijkorp.ic2modernadapter.kinetic;

import com.shipovskijkorp.ic2modernadapter.content.ContentIdentity;
import net.minecraft.world.item.ItemStack;

public enum RotorSpec {
    WOOD("wood",5,10800,.25,10,60), BRONZE("bronze",7,86400,.5,14,75),
    IRON("iron",7,86400,.5,14,75), STEEL("steel",9,172800,.75,17,90),
    CARBON("carbon",11,604800,1,20,110);
    public final String material, id;
    public final int diameter, durability, minWind, maxWind;
    public final double efficiency;
    RotorSpec(String material,int diameter,int durability,double efficiency,int minWind,int maxWind) {
        this.material=material; this.id="rotor_"+material; this.diameter=diameter;
        this.durability=durability; this.efficiency=efficiency; this.minWind=minWind; this.maxWind=maxWind;
    }
    public static RotorSpec find(String id) { for(var r:values()) if(r.id.equals(id)) return r; return null; }
    public static RotorSpec of(ItemStack stack) { return find(ContentIdentity.itemPath(stack)); }
    public boolean acceptsWater() { return this!=WOOD; }
}
