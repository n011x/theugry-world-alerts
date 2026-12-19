package com.theugry.worldalerts.registry;

import com.theugry.worldalerts.WorldAlertsMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Sound registry for THEUGRY World Alerts.
 * All boss awakening profiles share the unified {@link #BOSS_AWAKEN} audio signature.
 */
public final class ModSounds {
    public static final DeferredRegister<SoundEvent> SOUND_EVENTS =
            DeferredRegister.create(Registries.SOUND_EVENT, WorldAlertsMod.MOD_ID);

    public static final ResourceLocation BOSS_AWAKEN_ID =
            ResourceLocation.fromNamespaceAndPath(WorldAlertsMod.MOD_ID, "boss_awaken");

    public static final DeferredHolder<SoundEvent, SoundEvent> BOSS_AWAKEN =
            SOUND_EVENTS.register("boss_awaken", () -> SoundEvent.createVariableRangeEvent(BOSS_AWAKEN_ID));

    private ModSounds() {
    }
}
