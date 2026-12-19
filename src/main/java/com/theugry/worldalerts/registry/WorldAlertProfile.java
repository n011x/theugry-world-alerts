package com.theugry.worldalerts.registry;

import net.minecraft.resources.ResourceLocation;

/**
 * Immutable visual, localization, and timing profile for a registered world alert event type.
 * All boss profiles share the unified {@code boss_awaken} sound cue while using unique local icons.
 */
public record WorldAlertProfile(
        ResourceLocation id,
        ResourceLocation themeId,
        String titleTranslationKey,
        String subtitleTranslationKey,
        String chatTranslationKey,
        ResourceLocation iconTexture,
        int backgroundArgb,
        int borderArgb,
        int innerBorderArgb,
        int cornerAccentArgb,
        int titleColorRgb,
        int subtitleColorRgb,
        int iconGlowRgb,
        float openSeconds,
        float holdSeconds,
        float closeSeconds,
        int ttlMillis
) {
    public float totalDurationSeconds() {
        return openSeconds + holdSeconds + closeSeconds;
    }
}
