package com.shipovskijkorp.ic2modernadapter.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record QuantumInputPayload(int flags) implements CustomPacketPayload {
    public static final Type<QuantumInputPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("ic2_modern_adapter", "quantum_input"));
    public static final StreamCodec<RegistryFriendlyByteBuf, QuantumInputPayload> CODEC = new StreamCodec<>() {
        @Override public QuantumInputPayload decode(RegistryFriendlyByteBuf buf) { return new QuantumInputPayload(buf.readUnsignedByte()); }
        @Override public void encode(RegistryFriendlyByteBuf buf, QuantumInputPayload payload) { buf.writeByte(payload.flags()); }
    };
    @Override public Type<QuantumInputPayload> type() { return TYPE; }
}
