package com.shipovskijkorp.ic2modernadapter.mixin;

import com.shipovskijkorp.ic2modernadapter.boat.IndustrialBoat;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Boat.class)
public abstract class IndustrialBoatMixin {
    @Shadow private boolean inputUp;
    @Unique private Vec3 ic2ma$beforeThrust;

    @Inject(method="controlBoat",at=@At("HEAD"))
    private void ic2ma$before(CallbackInfo ci) {
        if((Object)this instanceof IndustrialBoat boat) ic2ma$beforeThrust=boat.getDeltaMovement();
    }
    @Inject(method="controlBoat",at=@At("RETURN"))
    private void ic2ma$after(CallbackInfo ci) {
        if(!((Object)this instanceof IndustrialBoat boat) || ic2ma$beforeThrust==null) return;
        Vec3 motion=ic2ma$beforeThrust.add(boat.getDeltaMovement().subtract(ic2ma$beforeThrust)
                .scale(boat.kind().acceleration(inputUp && boat.canBoost())));
        double length=Math.hypot(motion.x,motion.z), limit=boat.kind().speedLimit;
        if(length>limit) motion=new Vec3(motion.x*limit/length,motion.y,motion.z*limit/length);
        boat.setDeltaMovement(motion);
        ic2ma$beforeThrust=null;
    }
}
