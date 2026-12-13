package com.shipovskijkorp.ic2modernadapter.mixin;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(ServerGamePacketListenerImpl.class)
public interface QuantumFlightConnectionAccessor {
    @Accessor("aboveGroundTickCount") void ic2ma$setAboveGroundTickCount(int value);
}
