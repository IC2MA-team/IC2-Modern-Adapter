package com.shipovskijkorp.ic2modernadapter.content.item.armor;

import com.shipovskijkorp.ic2modernadapter.platform.registry.DeferredRegistry;
import com.shipovskijkorp.ic2modernadapter.platform.registry.RegistryBinder;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public final class JetpackSounds {
    private static final DeferredRegistry<SoundEvent> SOUNDS = DeferredRegistry.create(Registries.SOUND_EVENT, "ic2ma");
    public static final ResourceLocation LOOP_ID = ResourceLocation.tryParse("ic2ma:jetpack_loop");
    private static final Supplier<SoundEvent> LOOP = SOUNDS.register("jetpack_loop", () -> SoundEvent.createVariableRangeEvent(LOOP_ID));
    private JetpackSounds() {}
    public static void register(RegistryBinder binder) { SOUNDS.bind(binder); }
    public static SoundEvent loop() { return LOOP.get(); }
}
