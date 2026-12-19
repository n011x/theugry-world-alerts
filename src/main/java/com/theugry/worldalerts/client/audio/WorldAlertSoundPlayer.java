package com.theugry.worldalerts.client.audio;

import com.theugry.worldalerts.config.WorldAlertsClientConfig;
import com.theugry.worldalerts.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundSource;

/**
 * Plays the unified non-positional boss-awakening SFX once per alert open.
 * Uses {@link SoundSource#MASTER} via {@link SimpleSoundInstance#forUI} so it respects
 * vanilla Master volume and never conflicts with THEUGRY Music Director ({@link SoundSource#MUSIC}).
 */
public final class WorldAlertSoundPlayer {
    private WorldAlertSoundPlayer() {
    }

    public static void playBossAwaken() {
        if (!WorldAlertsClientConfig.SOUND_ENABLED.get()) {
            return;
        }
        float volume = (float) Math.clamp(WorldAlertsClientConfig.SOUND_VOLUME.get(), 0.0, 1.0);
        if (volume <= 0.001f) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.getSoundManager() == null) {
            return;
        }
        // SimpleSoundInstance.forUI uses SoundSource.MASTER, Attenuation.NONE, non-looping.
        mc.getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.BOSS_AWAKEN.get(), 1.0f, volume));
    }
}
