package com.shipovskijkorp.ic2modernadapter.client;

import com.shipovskijkorp.ic2modernadapter.content.item.armor.JetpackSounds;
import com.shipovskijkorp.ic2modernadapter.content.item.armor.QuantumMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** A single local looping source follows the wearer; it stops on landing, removal or disconnect. */
public final class JetpackAudio extends AbstractTickableSoundInstance {
    private static JetpackAudio current;
    private final LocalPlayer player;
    private JetpackAudio(LocalPlayer player) {
        super(JetpackSounds.loop(), SoundSource.PLAYERS, RandomSource.create());
        this.player = player;
        looping = true;
        delay = 0;
        volume = 1F;
        updatePosition();
    }
    private void updatePosition() {
        x = player.getX(); y = player.getY() + 1.2; z = player.getZ();
    }
    @Override public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != player || !QuantumMotion.clientFlightActive(player)) stop();
        else updatePosition();
    }
    public static void update(Minecraft mc) {
        boolean active = mc.player != null && QuantumMotion.clientFlightActive(mc.player);
        if (current != null && (!active || current.player != mc.player || current.isStopped())) {
            current.stop(); mc.getSoundManager().stop(current); current = null;
        }
        if (active && current == null && mc.getSoundManager().getSoundEvent(JetpackSounds.LOOP_ID) != null) {
            current = new JetpackAudio(mc.player);
            mc.getSoundManager().play(current);
        }
    }
}
